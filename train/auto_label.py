# -*- coding: utf-8 -*-
"""用 COCO 预训练 YOLO 自动标注图片中的鸟类，生成 YOLO 单类(0=bird)标签。

新版（v2）改动点：
  1. 默认模型 yolov8s.pt -> yolo11s.pt（更准，用于清洗 v1 的自动标注噪声）。
  2. 默认 conf 0.25 -> 0.5（压掉 COCO 把背景误框成鸟的小框）。
  3. 新增「只留最大框」开关 --keep-max-only（默认开，单鸟特写只留最大框）。
  4. 新增最小面积过滤 --min-area、长宽比过滤 --min-ratio/--max-ratio（消掉异常框）。

典型用法：
  # 清洗单鸟特写（只留最大框、去小框噪声）
  py -3 train/auto_label.py 图片目录 标签目录
  # 标注大场景多鸟图（保留所有鸟，阈值放宽）
  py -3 train/auto_label.py 图片目录 标签目录 --no-keep-max-only --conf 0.35 --min-area 0.0003
"""
import argparse
import io
import sys
from pathlib import Path

sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding="utf-8", errors="replace")

import env_check
from ultralytics import YOLO

# COCO 数据集中 bird 的类别编号是 14
COCO_BIRD_ID = 14


# =====================================================================
# 旧版 v1 实现（保留参考，不再使用）
# 用法：python auto_label.py 图片目录 标签目录 --conf 0.25
# =====================================================================
'''
import argparse
import io
import sys
from pathlib import Path

sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding="utf-8", errors="replace")

import env_check
from ultralytics import YOLO

# COCO 数据集中 bird 的类别编号是 14
COCO_BIRD_ID = 14


def auto_label(img_dir, label_dir, model_weights, conf, device="cpu"):
    """用 COCO 预训练 YOLO 把图里的鸟自动框出来，生成 YOLO 单类(0=bird)标签"""
    model = YOLO(model_weights)
    img_dir, label_dir = Path(img_dir), Path(label_dir)
    label_dir.mkdir(parents=True, exist_ok=True)

    exts = {".jpg", ".jpeg", ".png", ".bmp", ".webp"}
    imgs = [p for p in img_dir.iterdir() if p.suffix.lower() in exts]

    for img in imgs:
        r = model.predict(source=str(img), conf=conf, device=device, verbose=False)[0]
        h, w = r.orig_shape                     # (高, 宽)
        lines = []
        if r.boxes is not None:
            for c, xyxy in zip(r.boxes.cls.cpu().numpy(), r.boxes.xyxy.cpu().numpy()):
                if int(c) != COCO_BIRD_ID:      # 只保留 bird，过滤掉其他类
                    continue
                x1, y1, x2, y2 = xyxy
                cx = ((x1 + x2) / 2) / w        # 中心点 x，归一化
                cy = ((y1 + y2) / 2) / h        # 中心点 y，归一化
                bw = (x2 - x1) / w              # 宽，归一化
                bh = (y2 - y1) / h              # 高，归一化
                lines.append(f"0 {cx:.6f} {cy:.6f} {bw:.6f} {bh:.6f}")

        # 没有鸟的图写空文件（作为背景负样本）
        (label_dir / f"{img.stem}.txt").write_text(
            "\\n".join(lines) + ("\\n" if lines else "")
        )

    print(f"完成：共处理 {len(imgs)} 张，标签已写入 {label_dir}")


if __name__ == "__main__":
    parser = argparse.ArgumentParser(
        description="用 COCO 预训练 YOLO 自动标注图片中的鸟类，生成 YOLO 单类标签"
    )
    parser.add_argument("img_dir", help="要自动标注的图片所在文件夹")
    parser.add_argument("label_dir", help="生成的 YOLO txt 标签保存文件夹")
    parser.add_argument(
        "--model", default="yolov8s.pt",
        help="COCO 预训练权重（默认 yolov8s.pt，可选 yolov8n/s/m）",
    )
    parser.add_argument(
        "--conf", type=float, default=0.25,
        help="置信度阈值（默认 0.25，小鸟漏检多时可降到 0.15）",
    )
    args = parser.parse_args()

    # 自动检测 GPU / CPU（跑模型建议用 GPU，缺失时只提示、不强退）
    device, cuda_ok = env_check.check_env(require_cuda=False)
    print(f"使用设备：{'GPU' if cuda_ok else 'CPU'}\\n")

    auto_label(args.img_dir, args.label_dir, args.model, args.conf, device=device)
'''


# =====================================================================
# 新版 v2 实现
# =====================================================================

def _filter_boxes(boxes, w, h, keep_max_only, min_area, min_ratio, max_ratio):
    """过滤检测框：类别过滤后做「最大框 / 最小面积 / 长宽比」清洗。

    返回按面积降序排列的框列表 [(x1,y1,x2,y2), ...]。
    """
    img_area = w * h
    kept = []
    for c, xyxy in zip(boxes.cls.cpu().numpy(), boxes.xyxy.cpu().numpy()):
        if int(c) != COCO_BIRD_ID:              # 只保留 bird
            continue
        x1, y1, x2, y2 = xyxy
        bw, bh = x2 - x1, y2 - y1
        if bw <= 0 or bh <= 0:
            continue
        area_frac = (bw * bh) / img_area if img_area else 0.0
        if area_frac < min_area:                # 面积过小（多为背景误检）
            continue
        ratio = bw / bh
        if ratio < min_ratio or ratio > max_ratio:   # 长宽比异常
            continue
        kept.append((area_frac, x1, y1, x2, y2))

    if keep_max_only and kept:
        kept = [max(kept, key=lambda b: b[0])]  # 只留最大框
    kept.sort(key=lambda b: b[0], reverse=True)
    return [b[1:] for b in kept]


def auto_label(img_dir, label_dir, model_weights, conf, device="cpu",
               keep_max_only=True, min_area=0.001, min_ratio=0.1, max_ratio=10.0):
    """自动标注：生成 YOLO 单类(0=bird)标签，无鸟写空文件（作负样本）。"""
    model = YOLO(model_weights)
    img_dir, label_dir = Path(img_dir), Path(label_dir)
    label_dir.mkdir(parents=True, exist_ok=True)

    exts = {".jpg", ".jpeg", ".png", ".bmp", ".webp"}
    imgs = [p for p in img_dir.iterdir() if p.suffix.lower() in exts]

    for img in imgs:
        r = model.predict(source=str(img), conf=conf, device=device, verbose=False)[0]
        h, w = r.orig_shape                     # (高, 宽)
        lines = []
        if r.boxes is not None:
            for x1, y1, x2, y2 in _filter_boxes(
                    r.boxes, w, h, keep_max_only, min_area, min_ratio, max_ratio):
                cx = ((x1 + x2) / 2) / w        # 中心点 x，归一化
                cy = ((y1 + y2) / 2) / h        # 中心点 y，归一化
                bw = (x2 - x1) / w              # 宽，归一化
                bh = (y2 - y1) / h              # 高，归一化
                lines.append(f"0 {cx:.6f} {cy:.6f} {bw:.6f} {bh:.6f}")

        # 没有鸟的图写空文件（作为背景负样本）
        (label_dir / f"{img.stem}.txt").write_text(
            "\n".join(lines) + ("\n" if lines else "")
        )

    print(f"完成：共处理 {len(imgs)} 张，标签已写入 {label_dir}")


if __name__ == "__main__":
    parser = argparse.ArgumentParser(
        description="用 COCO 预训练 YOLO 自动标注图片中的鸟类，生成 YOLO 单类标签"
    )
    parser.add_argument("img_dir", help="要自动标注的图片所在文件夹")
    parser.add_argument("label_dir", help="生成的 YOLO txt 标签保存文件夹")
    parser.add_argument(
        "--model", default="yolo11s.pt",
        help="COCO 预训练权重（默认 yolo11s.pt，可选 yolov8s/yolov8m/yolo11m）",
    )
    parser.add_argument(
        "--conf", type=float, default=0.5,
        help="置信度阈值（默认 0.5，压掉背景误检；漏检多可降到 0.3）",
    )
    parser.add_argument(
        "--keep-max-only", action=argparse.BooleanOptionalAction, default=True,
        help="单鸟特写只留最大框（默认开）；标注大场景多鸟图用 --no-keep-max-only",
    )
    parser.add_argument(
        "--min-area", type=float, default=0.001,
        help="框面积占图面积的最小阈值，过滤过小框（默认 0.001 = 0.1%%）",
    )
    parser.add_argument(
        "--min-ratio", type=float, default=0.1,
        help="框宽高比下限（默认 0.1）",
    )
    parser.add_argument(
        "--max-ratio", type=float, default=10.0,
        help="框宽高比上限（默认 10.0）",
    )
    args = parser.parse_args()

    # 自动检测 GPU / CPU（跑模型建议用 GPU，缺失时只提示、不强退）
    device, cuda_ok = env_check.check_env(require_cuda=False)
    print(f"使用设备：{'GPU' if cuda_ok else 'CPU'}\n")

    auto_label(args.img_dir, args.label_dir, args.model, args.conf, device=device,
               keep_max_only=args.keep_max_only, min_area=args.min_area,
               min_ratio=args.min_ratio, max_ratio=args.max_ratio)
