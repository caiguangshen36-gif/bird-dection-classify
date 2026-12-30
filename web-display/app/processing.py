# -*- coding: utf-8 -*-
"""图像预处理与后处理（与 ultralytics 对齐）。

关键约定（已对照本机 ultralytics 8.4.115 源码核实）：
- 检测模型输入：BGR、letterbox（短边等比缩放 + 灰边 114 补齐）+ /255，无均值方差归一化。
- 检测模型输出：shape (1, 4+nc, N)，前 4 行 = cx,cy,w,h（输入像素坐标），后 nc 行 = 类别置信度（已 sigmoid）。
- 分类模型输入：RGB、Resize(短边到 imgsz) + CenterCrop(imgsz×imgsz) + /255。
- 分类模型输出：shape (1, nc)。本模型导出时 ONNX 图已带 softmax（输出即概率、和为 1），
  但不同导出方式可能输出 logits，统一用 to_probs() 兼容两者。

注意检测用 BGR、分类用 RGB，两者颜色空间相反。
"""
import cv2
import numpy as np


def letterbox(img_bgr, new_shape=(640, 640), color=(114, 114, 114)):
    """等比缩放 + 居中灰边补齐。返回 (padded_bgr, ratio, (left, top))。img_bgr: HWC uint8。"""
    shape = img_bgr.shape[:2]  # h, w
    r = min(new_shape[0] / shape[0], new_shape[1] / shape[1])
    new_unpad = (round(shape[1] * r), round(shape[0] * r))  # w, h
    dw = new_shape[1] - new_unpad[0]
    dh = new_shape[0] - new_unpad[1]
    dw, dh = dw / 2, dh / 2
    top, bottom = round(dh - 0.1), round(dh + 0.1)
    left, right = round(dw - 0.1), round(dw + 0.1)
    padded = cv2.resize(img_bgr, new_unpad, interpolation=cv2.INTER_LINEAR)
    padded = cv2.copyMakeBorder(padded, top, bottom, left, right, cv2.BORDER_CONSTANT, value=color)
    return padded, r, (left, top)


def hwc_to_nchw_float(img):
    """HWC uint8 -> CHW float32 [0,1]，不改通道顺序。"""
    return np.ascontiguousarray(img.transpose(2, 0, 1)).astype(np.float32) / 255.0


def classify_preprocess(crop_rgb, size=224):
    """分类输入预处理：RGB HWC uint8 -> (1, 3, size, size) float32 [0,1]。"""
    h, w = crop_rgb.shape[:2]
    scale = size / min(h, w)
    nh, nw = round(h * scale), round(w * scale)
    resized = cv2.resize(crop_rgb, (nw, nh), interpolation=cv2.INTER_LINEAR)
    top = (nh - size) // 2
    left = (nw - size) // 2
    cropped = resized[top:top + size, left:left + size]
    return hwc_to_nchw_float(cropped)[None]


def softmax(x):
    e = np.exp(x - np.max(x))
    return e / e.sum()


def to_probs(output):
    """分类输出 -> 概率。兼容两种 ONNX 导出：
    - 已带 softmax（非负且和约等于 1）→ 直接使用；
    - 原始 logits → 做一次 softmax。

    若对「已是概率」的输出再做 softmax，会把尖峰分布抹平成近均匀分布，
    使分类置信度从 ~99% 塌到 ~1/nc（双重 softmax bug）。
    """
    if output.size > 0 and float(output.min()) >= 0.0 and abs(float(output.sum()) - 1.0) < 1e-3:
        return output
    return softmax(output)


def decode_detections(output, conf_thresh=0.25, iou_thresh=0.45):
    """检测输出 -> (xyxy[N,4], conf[N])，已完成置信度过滤 + NMS。"""
    pred = output[0]  # (4+nc, N)
    boxes = pred[:4]  # (4, N) cx,cy,w,h
    scores = pred[4:]  # (nc, N) 已 sigmoid
    conf = scores.max(axis=0) if scores.shape[0] > 1 else scores[0]
    keep = conf >= conf_thresh
    boxes, conf = boxes[:, keep], conf[keep]
    if boxes.shape[1] == 0:
        return np.zeros((0, 4), dtype=np.float32), np.zeros((0,), dtype=np.float32)

    cx, cy, bw, bh = boxes[0], boxes[1], boxes[2], boxes[3]
    xyxy = np.stack([cx - bw / 2, cy - bh / 2, cx + bw / 2, cy + bh / 2], axis=1)
    idx = nms(xyxy, conf, iou_thresh)
    return xyxy[idx], conf[idx]


def nms(boxes, scores, iou_thresh):
    """numpy 版 NMS，返回保留框索引。"""
    if len(boxes) == 0:
        return np.array([], dtype=int)
    x1, y1 = boxes[:, 0], boxes[:, 1]
    x2, y2 = boxes[:, 2], boxes[:, 3]
    areas = (x2 - x1) * (y2 - y1)
    order = scores.argsort()[::-1]
    keep = []
    while order.size > 0:
        i = order[0]
        keep.append(i)
        if order.size == 1:
            break
        xx1 = np.maximum(x1[i], x1[order[1:]])
        yy1 = np.maximum(y1[i], y1[order[1:]])
        xx2 = np.minimum(x2[i], x2[order[1:]])
        yy2 = np.minimum(y2[i], y2[order[1:]])
        inter = np.maximum(0.0, xx2 - xx1) * np.maximum(0.0, yy2 - yy1)
        iou = inter / (areas[i] + areas[order[1:]] - inter + 1e-16)
        order = order[1:][iou <= iou_thresh]
    return np.array(keep, dtype=int)


def rescale_boxes(xyxy, ratio, left, top):
    """把 letterbox 空间坐标还原到原图像素坐标。"""
    out = xyxy.astype(np.float32).copy()
    out[:, [0, 2]] = (out[:, [0, 2]] - left) / ratio
    out[:, [1, 3]] = (out[:, [1, 3]] - top) / ratio
    return out


def clip_boxes(xyxy, width, height):
    """把框裁进图片边界内。"""
    out = xyxy.copy()
    out[:, 0] = np.clip(out[:, 0], 0, width)
    out[:, 1] = np.clip(out[:, 1], 0, height)
    out[:, 2] = np.clip(out[:, 2], 0, width)
    out[:, 3] = np.clip(out[:, 3], 0, height)
    return out


def expand_box(box, ratio, width, height):
    """把检测框四周按比例外扩（ratio 为各边相对框宽/高的比例），并裁回图片边界。

    仅用于生成分类输入 crop（v2 需要鸟身外扩 15% 保留背景）；返回给前端的 bbox
    仍是原始检测框，不受此影响。ratio=0 时等价于原框。
    """
    x1, y1, x2, y2 = box
    bw = x2 - x1
    bh = y2 - y1
    dx = bw * ratio
    dy = bh * ratio
    return (
        max(0.0, float(x1) - dx),
        max(0.0, float(y1) - dy),
        min(float(width), float(x2) + dx),
        min(float(height), float(y2) + dy),
    )
