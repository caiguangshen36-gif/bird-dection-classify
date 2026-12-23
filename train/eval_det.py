# -*- coding: utf-8 -*-
"""检测模型场景评测：对比 v1/v2 的误检/漏检。

在场景评测集（大场景含鸟 + 纯背景）上跑检测，输出：
  TP / FP（误检）/ FN（漏检）/ precision / recall / F1 / AP@0.5 / 背景误检数

评测集组织（YOLO 目录，图片与标签同名）：
  --img-dir   图片目录（含鸟大场景 + 纯背景）
  --label-dir 对应 GT 标签目录；纯背景图的标签为空文件（无目标）

用法（v1/v2 分别跑，结果用 --save 留档对比）：
  py -3 train/eval_det.py --model bird_det.onnx     --img-dir <评测集images> --label-dir <评测集labels> --name v1 --save v1_result.json
  py -3 train/eval_det.py --model bird_det_v2.onnx  --img-dir <评测集images> --label-dir <评测集labels> --name v2 --save v2_result.json
"""
import argparse
import io
import json
import sys
from pathlib import Path

sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding="utf-8", errors="replace")

import numpy as np
from ultralytics import YOLO

EXTS = {".jpg", ".jpeg", ".png", ".bmp", ".webp"}


def _load_gt(label_path, img_w, img_h):
    """读取 YOLO 标签（class cx cy w h 归一化），返回像素坐标 xyxy 的 GT 框列表。"""
    boxes = []
    if not label_path.exists():
        return boxes
    for line in label_path.read_text(encoding="utf-8").splitlines():
        line = line.strip()
        if not line:
            continue
        parts = line.split()
        if len(parts) < 5:
            continue
        if int(float(parts[0])) != 0:      # 单类 bird
            continue
        _, cx, cy, bw, bh = (float(p) for p in parts[:5])
        boxes.append([
            (cx - bw / 2) * img_w, (cy - bh / 2) * img_h,
            (cx + bw / 2) * img_w, (cy + bh / 2) * img_h,
        ])
    return boxes


def _iou(a, b):
    ax1, ay1, ax2, ay2 = a
    bx1, by1, bx2, by2 = b
    ix1, iy1 = max(ax1, bx1), max(ay1, by1)
    ix2, iy2 = min(ax2, bx2), min(ay2, by2)
    inter = max(0.0, ix2 - ix1) * max(0.0, iy2 - iy1)
    union = (ax2 - ax1) * (ay2 - ay1) + (bx2 - bx1) * (by2 - by1) - inter
    return inter / union if union > 0 else 0.0


def _match(gt_boxes, pred_boxes, iou_thresh):
    """按置信度降序贪心匹配，返回 (tp, fp, fn, tp_confs, fp_confs)。"""
    matched = [False] * len(gt_boxes)
    tp = fp = 0
    tp_confs, fp_confs = [], []
    for conf, box in sorted(pred_boxes, key=lambda p: -p[0]):
        best_iou, best_j = -1.0, -1
        for j, gt in enumerate(gt_boxes):
            if matched[j]:
                continue
            iou = _iou(box, gt)
            if iou > best_iou:
                best_iou, best_j = iou, j
        if best_iou >= iou_thresh:
            matched[best_j] = True
            tp += 1
            tp_confs.append(conf)
        else:
            fp += 1
            fp_confs.append(conf)
    fn = len(gt_boxes) - sum(matched)
    return tp, fp, fn, tp_confs, fp_confs


def _ap11(all_flags, total_gt):
    """11 点插值 AP@0.5。all_flags: [(conf, is_tp)]。"""
    if total_gt == 0:
        return 0.0
    all_flags.sort(key=lambda x: -x[0])
    tp, fp = 0, 0
    recalls, precisions = [], []
    for _, is_tp in all_flags:
        if is_tp:
            tp += 1
        else:
            fp += 1
        recalls.append(tp / total_gt)
        precisions.append(tp / (tp + fp) if (tp + fp) > 0 else 0.0)
    ap = 0.0
    for t in np.arange(0.0, 1.01, 0.1):
        p = max([p for r, p in zip(recalls, precisions) if r >= t] or [0.0])
        ap += p / 11.0
    return float(ap)


def main():
    ap = argparse.ArgumentParser(description="检测模型场景评测")
    ap.add_argument("--model", required=True, help="模型路径（.pt 或 .onnx）")
    ap.add_argument("--img-dir", required=True, help="评测集图片目录")
    ap.add_argument("--label-dir", required=True, help="评测集 GT 标签目录（背景图为空文件）")
    ap.add_argument("--conf", type=float, default=0.25, help="检测置信度阈值")
    ap.add_argument("--iou", type=float, default=0.5, help="匹配 IoU 阈值")
    ap.add_argument("--imgsz", type=int, default=640, help="推理输入尺寸")
    ap.add_argument("--bird-class", type=int, default=0,
                    help="bird 类别编号（自训单类=0，COCO 预训练=14）")
    ap.add_argument("--name", default="", help="本次评测的名字（如 v1/v2）")
    ap.add_argument("--save", default=None, help="结果 JSON 输出路径")
    ap.add_argument("--device", default=None, help="推理设备（默认自动）")
    args = ap.parse_args()

    model = YOLO(args.model)
    img_dir = Path(args.img_dir)
    label_dir = Path(args.label_dir)
    imgs = sorted(p for p in img_dir.iterdir() if p.suffix.lower() in EXTS)

    tp = fp = fn = 0
    bg_fp = 0
    n_with_bird = 0
    n_background = 0
    all_flags = []  # (conf, is_tp)

    for img in imgs:
        r = model.predict(source=str(img), conf=args.conf, imgsz=args.imgsz,
                          device=args.device, verbose=False)[0]
        h, w = r.orig_shape
        gt = _load_gt(label_dir / f"{img.stem}.txt", w, h)
        if not gt:
            n_background += 1
        else:
            n_with_bird += 1

        preds = []
        if r.boxes is not None:
            for c, conf, xyxy in zip(r.boxes.cls.cpu().numpy(),
                                     r.boxes.conf.cpu().numpy(),
                                     r.boxes.xyxy.cpu().numpy()):
                if int(c) != args.bird_class:
                    continue
                preds.append((float(conf), [float(v) for v in xyxy]))

        i_tp, i_fp, i_fn, tp_c, fp_c = _match(gt, preds, args.iou)
        tp += i_tp
        fp += i_fp
        fn += i_fn
        if not gt:
            bg_fp += i_fp
        for conf in tp_c:
            all_flags.append((conf, True))
        for conf in fp_c:
            all_flags.append((conf, False))

    precision = tp / (tp + fp) if (tp + fp) > 0 else 0.0
    recall = tp / (tp + fn) if (tp + fn) > 0 else 0.0
    f1 = 2 * precision * recall / (precision + recall) if (precision + recall) > 0 else 0.0
    ap50 = _ap11(all_flags, tp + fn)

    result = {
        "name": args.name,
        "model": args.model,
        "conf": args.conf,
        "iou": args.iou,
        "num_images": len(imgs),
        "num_with_bird": n_with_bird,
        "num_background": n_background,
        "tp": tp, "fp": fp, "fn": fn,
        "background_fp": bg_fp,
        "precision": round(precision, 4),
        "recall": round(recall, 4),
        "f1": round(f1, 4),
        "ap50": round(ap50, 4),
    }

    print("=" * 60)
    print(f"评测：{args.name or args.model}")
    print("=" * 60)
    print(f"图片 {len(imgs)} 张（含鸟 {n_with_bird} / 纯背景 {n_background}）")
    print(f"TP={tp}  FP(误检)={fp}  FN(漏检)={fn}  背景误检={bg_fp}")
    print(f"precision={result['precision']}  recall={result['recall']}  "
          f"F1={result['f1']}  AP@0.5={result['ap50']}")

    if args.save:
        Path(args.save).write_text(
            json.dumps(result, ensure_ascii=False, indent=2), encoding="utf-8")
        print(f"结果已写：{args.save}")


if __name__ == "__main__":
    main()
