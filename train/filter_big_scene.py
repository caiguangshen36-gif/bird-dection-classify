# -*- coding: utf-8 -*-
"""从 raw_birds 里过滤出「大场景含鸟」图（鸟占画面 < 阈值）。

判据：用 COCO 预训练检测模型跑一遍，保留「至少检出 1 只鸟 && 最大鸟框面积占比 < 阈值」的图。
保留的图拷贝到 big_scene/，并写 filter_result.csv 记录每张图的状态。

用法：
  py -3 train/filter_big_scene.py --root E:/bird_det_v2 --model yolo11s.pt --conf 0.25 --area 0.5
"""
import argparse
import csv
import io
import sys
from pathlib import Path

sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding="utf-8", errors="replace")

from ultralytics import YOLO

COCO_BIRD_ID = 14
AREA_THRESH = 0.5  # 最大鸟框面积 / 图面积 < 0.5 视为"大场景"


def main():
    ap = argparse.ArgumentParser(description="过滤出大场景含鸟图")
    ap.add_argument("--root", default="E:/bird_det_v2", help="数据根目录（含 raw_birds/）")
    ap.add_argument("--model", default="yolo11s.pt", help="检测模型权重")
    ap.add_argument("--conf", type=float, default=0.25, help="检测置信度阈值")
    ap.add_argument("--area", type=float, default=AREA_THRESH,
                    help="最大鸟框面积占比阈值，小于它判为大场景")
    args = ap.parse_args()

    root = Path(args.root)
    raw_dir = root / "raw_birds"
    out_dir = root / "big_scene"
    out_dir.mkdir(parents=True, exist_ok=True)

    if not raw_dir.exists():
        raise SystemExit(f"找不到 {raw_dir}，请先运行 fetch_det_v2_data.py")

    model = YOLO(args.model)
    exts = {".jpg", ".jpeg", ".png", ".bmp", ".webp"}
    imgs = sorted(p for p in raw_dir.iterdir() if p.suffix.lower() in exts)

    kept = dropped_no_bird = dropped_closeup = 0
    rows = []
    print(f"待过滤图片：{len(imgs)}（面积阈值 {args.area}）")

    for i, img in enumerate(imgs):
        r = model.predict(source=str(img), conf=args.conf, verbose=False)[0]
        h, w = r.orig_shape
        area = w * h
        n_bird = 0
        max_frac = 0.0
        if r.boxes is not None:
            for c, xyxy in zip(r.boxes.cls.cpu().numpy(), r.boxes.xyxy.cpu().numpy()):
                if int(c) != COCO_BIRD_ID:
                    continue
                n_bird += 1
                x1, y1, x2, y2 = xyxy
                frac = ((x2 - x1) * (y2 - y1)) / area if area else 0.0
                max_frac = max(max_frac, frac)

        if n_bird == 0:
            status = "no_bird"
            dropped_no_bird += 1
        elif max_frac >= args.area:
            status = "closeup"
            dropped_closeup += 1
        else:
            status = "kept"
            kept += 1
            (out_dir / img.name).write_bytes(img.read_bytes())

        rows.append([img.name, n_bird, round(max_frac, 4), status])
        if (i + 1) % 200 == 0:
            print(f"  进度 {i + 1}/{len(imgs)}：kept={kept} "
                  f"no_bird={dropped_no_bird} closeup={dropped_closeup}", flush=True)

    res_path = root / "filter_result.csv"
    with open(res_path, "w", newline="", encoding="utf-8") as f:
        w = csv.writer(f)
        w.writerow(["filename", "n_bird", "max_bird_area_frac", "status"])
        w.writerows(rows)

    print(f"\n完成：kept={kept}（已拷贝到 {out_dir}）、"
          f"no_bird={dropped_no_bird}、closeup={dropped_closeup}")
    print(f"结果已写：{res_path}")


if __name__ == "__main__":
    main()
