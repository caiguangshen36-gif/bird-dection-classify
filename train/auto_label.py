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
    print(f"使用设备：{'GPU' if cuda_ok else 'CPU'}\n")

    auto_label(args.img_dir, args.label_dir, args.model, args.conf, device=device)
