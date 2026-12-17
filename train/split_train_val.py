# -*- coding: utf-8 -*-
"""
把按类别文件夹组织的图片，划分成 YOLO 分类训练所需的 train/val 结构。

输入结构（你现在 E:/深圳鸟种 已经是这个结构）：
    源目录/
        Aves4792/  (白头鹎) 若干图片
        Aves4777/  (红耳鹎) 若干图片
        ...

输出结构：
    输出目录/
        train/Aves4792/xxx.jpg
        val/  Aves4792/yyy.jpg
        ...

用法：
    python split_train_val.py -i "E:/深圳鸟种" -o "E:/深圳鸟种_dataset" --val 0.2
"""
import argparse
import io
import random
import shutil
import sys
from pathlib import Path

sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding="utf-8", errors="replace")

EXTS = {".jpg", ".jpeg", ".png", ".bmp", ".webp"}


def main():
    ap = argparse.ArgumentParser(description="按类别划分 train/val")
    ap.add_argument("-i", "--input", required=True, help="源目录（含类别子文件夹）")
    ap.add_argument("-o", "--output", required=True, help="输出目录（生成 train/ 和 val/）")
    ap.add_argument("--val", type=float, default=0.2, help="验证集比例，默认 0.2")
    ap.add_argument("--seed", type=int, default=0, help="随机种子，默认 0")
    args = ap.parse_args()

    src = Path(args.input)
    dst = Path(args.output)
    random.seed(args.seed)

    classes = sorted(d for d in src.iterdir() if d.is_dir())
    if not classes:
        raise SystemExit(f"源目录里没找到类别文件夹: {src}")

    total_train = total_val = 0
    for c in classes:
        imgs = [p for p in c.iterdir() if p.suffix.lower() in EXTS]
        if not imgs:
            print(f"[跳过] {c.name}: 无图片")
            continue
        random.shuffle(imgs)
        n_val = max(1, int(round(len(imgs) * args.val)))
        val_imgs, train_imgs = imgs[:n_val], imgs[n_val:]

        for split, files in (("train", train_imgs), ("val", val_imgs)):
            out_dir = dst / split / c.name
            out_dir.mkdir(parents=True, exist_ok=True)
            for p in files:
                shutil.copy2(p, out_dir / p.name)

        total_train += len(train_imgs)
        total_val += len(val_imgs)
        print(f"{c.name}: train {len(train_imgs):4d} / val {len(val_imgs):4d}")

    print(f"\n完成：{len(classes)} 个类别，train {total_train} / val {total_val}")
    print(f"输出目录：{dst.resolve()}")


if __name__ == "__main__":
    main()
