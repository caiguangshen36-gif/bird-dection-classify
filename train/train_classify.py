# -*- coding: utf-8 -*-
"""
用 Ultralytics YOLO 分类模式训练自己的分类模型。

会自动检测环境：有 GPU 用 GPU；没 GPU 会打印 CUDA 安装命令，并询问是否用 CPU 继续。

用法示例：
    python train_classify.py --data "E:/深圳鸟种_dataset"
    python train_classify.py --data "E:/深圳鸟种_dataset" --model yolo11s-cls.pt --epochs 80
    python train_classify.py --data "E:/深圳鸟种_dataset" --device cpu   # 强制用 CPU
"""
import argparse
import io
import sys

sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding="utf-8", errors="replace")

import env_check
from ultralytics import YOLO


def main():
    ap = argparse.ArgumentParser(description="训练 YOLO 分类模型")
    ap.add_argument("--data", required=True, help="数据集根目录（含 train/ 和 val/）")
    ap.add_argument("--model", default="yolo11n-cls.pt",
                    help="yolo11n-cls.pt / yolo11s-cls.pt / yolo11m-cls.pt；从零则用 yolo11n-cls.yaml")
    ap.add_argument("--epochs", type=int, default=50, help="训练轮数")
    ap.add_argument("--imgsz", type=int, default=224, help="输入图片尺寸")
    ap.add_argument("--batch", type=int, default=32, help="批大小，显存不足可降到 16")
    ap.add_argument("--device", default="auto", help="auto=自动；0=GPU；cpu=CPU")
    ap.add_argument("--name", default="shenzhen_birds", help="本次训练名称")
    args = ap.parse_args()

    # ---- 环境自检 + 自动选择设备 ----
    if args.device == "auto":
        device, cuda_ok = env_check.check_env(require_cuda=True)
        if not cuda_ok:
            ans = input("是否继续用 CPU 训练？(会很慢) [y/N]: ").strip().lower()
            if ans != "y":
                print("已取消。请先按上面的命令装好 CUDA 版 PyTorch 再重新运行。")
                return
        args.device = device
    else:
        # 用户手动指定了设备，做个校验
        if args.device != "cpu":
            import torch
            if not torch.cuda.is_available():
                env_check.print_cuda_help()
                print(f"警告：你指定了 device={args.device}，但 CUDA 不可用，已改回 CPU 继续。")
                args.device = "cpu"

    # .pt = 迁移学习（推荐）；.yaml = 随机初始化从零
    model = YOLO(args.model)

    model.train(
        data=args.data,
        epochs=args.epochs,
        imgsz=args.imgsz,
        batch=args.batch,
        device=args.device,
        project="runs/classify",
        name=args.name,
        patience=10,      # 连续 10 轮不提升就早停
        pretrained=True,  # 用 ImageNet 预训练权重（.yaml 从零时此参数无效）
    )
    print(f"\n训练完成，最佳权重：runs/classify/{args.name}/weights/best.pt")


if __name__ == "__main__":
    main()
