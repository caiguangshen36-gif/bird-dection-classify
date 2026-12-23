# -*- coding: utf-8 -*-
"""负样本脚本：给「无鸟图」批量生成空 YOLO 标签（无鸟 → 空 txt）。

负样本的标签必须是空文件（YOLO 约定：该图没有任何目标），检测训练时才能学到「这张图不是鸟」，
约束「不是鸟」这一路，压掉背景误检。

用法：
  # 只写空标签
  py -3 train/make_negative_labels.py --img-dir E:/bird_det_v2/negatives --label-dir E:/bird_det_v2/neg_labels
  # 同时把图片拷到目标 images 目录（便于直接组织成 YOLO 目录）
  py -3 train/make_negative_labels.py --img-dir E:/bird_det_v2/negatives \
      --label-dir E:/bird_det_dataset/labels/train --copy-to E:/bird_det_dataset/images/train
"""
import argparse
import shutil
from pathlib import Path

EXTS = {".jpg", ".jpeg", ".png", ".bmp", ".webp"}


def main():
    ap = argparse.ArgumentParser(description="给无鸟图批量写空 YOLO 标签")
    ap.add_argument("--img-dir", required=True, help="无鸟图片所在目录")
    ap.add_argument("--label-dir", required=True, help="空标签写入目录")
    ap.add_argument("--copy-to", default=None,
                    help="（可选）同时把图片拷到该目录，便于组织成 YOLO images/")
    args = ap.parse_args()

    img_dir = Path(args.img_dir)
    label_dir = Path(args.label_dir)
    label_dir.mkdir(parents=True, exist_ok=True)
    copy_to = Path(args.copy_to) if args.copy_to else None
    if copy_to:
        copy_to.mkdir(parents=True, exist_ok=True)

    imgs = sorted(p for p in img_dir.iterdir() if p.suffix.lower() in EXTS)
    n = 0
    for img in imgs:
        # 空标签文件（与图片同名）
        (label_dir / f"{img.stem}.txt").write_text("", encoding="utf-8")
        if copy_to:
            shutil.copy2(img, copy_to / img.name)
        n += 1

    print(f"完成：为 {n} 张无鸟图写了空标签 → {label_dir}")
    if copy_to:
        print(f"图片已拷贝 → {copy_to}")


if __name__ == "__main__":
    main()
