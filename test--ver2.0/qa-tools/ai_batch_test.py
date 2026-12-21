# -*- coding: utf-8 -*-
"""AI 两阶段引擎批量实测：坐标合法性 / 退化框 / 耗时分布 / 多鸟统计。

直接 import ai-service 的引擎（不依赖 FastAPI），用 PIL 读图（绕开 cv2.imread 中文路径缺陷）。
用法：  python ai_batch_test.py <图片目录或 glob> [数量]
"""
import sys
import time
import glob
from pathlib import Path

import numpy as np
from PIL import Image

# 把 ai-service 加入 sys.path 以 import app.engine
AI_SERVICE = Path(__file__).resolve().parents[2] / "ai-service"
sys.path.insert(0, str(AI_SERVICE))
from app.engine import TwoStageEngine  # noqa: E402


def main(pattern, limit=None):
    eng = TwoStageEngine()
    imgs = sorted(glob.glob(pattern))
    if limit:
        imgs = imgs[:limit]

    total = len(imgs)
    n_detected = 0
    n_boxes = 0
    n_oob = 0          # 越界框（x1<0 或 x2>width 等）
    n_degenerate = 0   # 退化框（宽或高 <= 0）
    n_edge = 0         # 贴边框（x2==width 或 y2==height）
    multi = 0          # 多鸟图
    times = []
    oob_samples = []
    edge_samples = []

    for p in imgs:
        try:
            im = Image.open(p).convert("RGB")
        except Exception:
            continue
        w, h = im.size
        rgb = np.asarray(im)
        t0 = time.perf_counter()
        dets = eng.predict(rgb)
        times.append((time.perf_counter() - t0) * 1000)

        if dets:
            n_detected += 1
            n_boxes += len(dets)
            if len(dets) > 1:
                multi += 1
        for d in dets:
            b = d["bbox"]
            x1, y1, x2, y2 = b["x1"], b["y1"], b["x2"], b["y2"]
            if x1 < 0 or y1 < 0 or x2 > w or y2 > h:
                n_oob += 1
                oob_samples.append((Path(p).name, (w, h), (x1, y1, x2, y2)))
            if x2 - x1 <= 0 or y2 - y1 <= 0:
                n_degenerate += 1
            if abs(x2 - w) < 1e-6 or abs(y2 - h) < 1e-6:
                n_edge += 1
                edge_samples.append((Path(p).name, (w, h), (x1, y1, x2, y2)))

    times = sorted(times)
    def pct(q):
        if not times:
            return 0.0
        return times[min(len(times) - 1, int(len(times) * q))]

    print("=" * 60)
    print(f"图片总数: {total}")
    print(f"检测到鸟的图: {n_detected}  ({100*n_detected/total:.1f}%)")
    print(f"总检测框数: {n_boxes}")
    print(f"多鸟图(>1 框): {multi}")
    print(f"越界框(x1<0 或 x2>width 等): {n_oob}")
    for s in oob_samples[:5]:
        print("   越界样例:", s)
    print(f"退化框(宽高<=0): {n_degenerate}")
    print(f"贴边框(x2==width 或 y2==height): {n_edge}")
    for s in edge_samples[:5]:
        print("   贴边样例:", s)
    if times:
        print(f"单图推理耗时(ms): min={times[0]:.0f} p50={pct(0.5):.0f} "
              f"p90={pct(0.9):.0f} max={times[-1]:.0f}")


if __name__ == "__main__":
    pattern = sys.argv[1] if len(sys.argv) > 1 else "D:/test_data/公园拍摄素材集/1215-128G/photos/*.JPG"
    limit = int(sys.argv[2]) if len(sys.argv) > 2 else None
    main(pattern, limit)
