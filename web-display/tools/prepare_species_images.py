# -*- coding: utf-8 -*-
"""从训练集为每个物种挑一张「比例接近 3:2」的图，统一居中裁切到 720×480（3:2）。

目的：让图鉴 100 张示例图画幅一致、无白边填充，观感整齐。
- 选图：优先 non-inat 图（训练集标准 3:2 照片），流式解析 JPEG 头取尺寸，早停找最接近 3:2 的；
- 处理：ImageOps.fit 等比放大 + 居中裁切到精确 3:2（源图本就接近 3:2，裁切极小）。

用法：.venv/Scripts/python tools/prepare_species_images.py
源目录换机器时改 SRC_BASE（训练集在 E:\\深圳鸟种分类图片）。
"""
import json
import struct
import sys
from pathlib import Path

from PIL import Image, ImageOps

sys.stdout.reconfigure(encoding="utf-8")

ROOT = Path(__file__).resolve().parent.parent
SRC_BASE = Path(r"E:\深圳鸟种分类图片")
DST_DIR = ROOT / "images" / "species"
CANVAS = (720, 480)          # 统一 3:2 画幅
QUALITY = 88
EXTS = {".jpg", ".jpeg", ".png", ".webp", ".bmp"}
TARGET = 1.5                 # 3:2
BAND = (1.35, 1.65)          # 足够接近 3:2 即早停


def jpeg_size(path):
    """只读 JPEG 头部流式解析宽高（跳过 APPn/EXIF 大段，很快）。非 JPEG 返回 None。"""
    try:
        f = open(path, "rb")
    except OSError:
        return None
    with f:
        if f.read(2) != b"\xff\xd8":
            return None
        while True:
            b = f.read(1)
            while b == b"\xff":
                b = f.read(1)
            if not b:
                return None
            marker = b[0]
            if marker in (0x01, 0xD0, 0xD1, 0xD2, 0xD3, 0xD4, 0xD5, 0xD6, 0xD7):
                continue
            if marker in (0xD9, 0xDA):
                return None
            seg = f.read(2)
            if len(seg) < 2:
                return None
            seglen = struct.unpack(">H", seg)[0]
            if marker in (0xC0, 0xC1, 0xC2, 0xC3, 0xC5, 0xC6, 0xC7, 0xC9, 0xCA, 0xCB, 0xCD, 0xCE, 0xCF):
                f.read(1)
                h = struct.unpack(">H", f.read(2))[0]
                w = struct.unpack(">H", f.read(2))[0]
                return w, h
            f.seek(seglen - 2, 1)


def img_size(path):
    s = jpeg_size(path)
    if s:
        return s
    if path.suffix.lower() in (".png", ".webp", ".bmp"):
        try:
            with Image.open(path) as im:
                return im.size
        except Exception:
            return None
    return None


def pick_source(folder):
    d = SRC_BASE / folder
    files = sorted(p for p in d.iterdir() if p.suffix.lower() in EXTS)
    numeric = [p for p in files if not p.stem.startswith("inat_")]
    inat = [p for p in files if p.stem.startswith("inat_")]
    best = None
    for p in numeric + inat:
        s = img_size(p)
        if not s or s[1] == 0:
            continue
        ar = s[0] / s[1]
        if best is None or abs(ar - TARGET) < abs(best[1] - TARGET):
            best = (p, ar)
        if BAND[0] <= ar <= BAND[1]:
            break
    return best


cn = json.load(open(ROOT / "models" / "class_names.json", encoding="utf-8"))
DST_DIR.mkdir(parents=True, exist_ok=True)

ok = 0
missing = []
ratios = []
for e in cn:
    idx = e["index"]
    dst = DST_DIR / f"{idx:03d}.jpg"
    best = pick_source(e["folder"])
    if not best:
        missing.append((idx, e["cn"], "无可用图片"))
        continue
    src, ar = best
    try:
        with Image.open(src) as im:
            im = ImageOps.exif_transpose(im)
            im = im.convert("RGB")
            im = ImageOps.fit(im, CANVAS, Image.Resampling.LANCZOS)  # 放大+居中裁切到 3:2
            im.save(dst, "JPEG", quality=QUALITY)
        ratios.append((e["cn"], round(ar, 2)))
        ok += 1
    except Exception as ex:  # noqa: BLE001
        missing.append((idx, e["cn"], f"{src.name}: {ex}"))

print(f"成功复制 {ok}/{len(cn)}")
print("选图比例范围: %.2f ~ %.2f" % (min(r[1] for r in ratios), max(r[1] for r in ratios)))
if missing:
    print("缺失/失败：")
    for m in missing:
        print("  ", m)

# image 字段不变（文件名仍为 {index:03d}.jpg）
for e in cn:
    e["image"] = f"/images/species/{e['index']:03d}.jpg"
json.dump(cn, open(ROOT / "models" / "class_names.json", "w", encoding="utf-8"),
          ensure_ascii=False, indent=2)
print("已写回 image 字段")
