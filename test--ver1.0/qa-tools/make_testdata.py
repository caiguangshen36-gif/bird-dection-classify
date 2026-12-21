# -*- coding: utf-8 -*-
"""生成 QA 测试图片素材。"""
import os
import random

from PIL import Image

OUT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "testdata")
PHOTOS = r"D:\test_data\公园拍摄素材集\1215-128G\photos"
os.makedirs(OUT, exist_ok=True)

# 1) PNG：从公园照片转一张 PNG
src_jpg = sorted(
    [os.path.join(PHOTOS, f) for f in os.listdir(PHOTOS) if f.lower().endswith(".jpg")]
)[0]
img = Image.open(src_jpg).convert("RGB")
img.save(os.path.join(OUT, "test.png"), "PNG")
print("png ok:", os.path.getsize(os.path.join(OUT, "test.png")))

# 2) 大图 >10MB：噪点 JPEG
w = h = 4200
big = Image.new("RGB", (w, h))
px = big.load()
for y in range(0, h, 4):
    for x in range(0, w, 4):
        c = (random.randint(0, 255), random.randint(0, 255), random.randint(0, 255))
        for dy in range(4):
            for dx in range(4):
                if y + dy < h and x + dx < w:
                    px[x + dx, y + dy] = c
big_path = os.path.join(OUT, "big.jpg")
big.save(big_path, "JPEG", quality=95)
size = os.path.getsize(big_path)
print("big.jpg bytes:", size, "MB:", round(size / 1048576, 2))

# 3) 伪造 JPEG：文本内容
with open(os.path.join(OUT, "fake.jpg"), "wb") as f:
    f.write(b"this is not an image, just plain text content")

# 4) GIF 改名 .jpg
gif = Image.new("P", (80, 80))
gif.putpalette([i for rgb in [(r, 0, 0) for r in range(256)] for i in rgb])
gif.save(os.path.join(OUT, "gif_disguised.jpg"), "GIF")
print("gif_disguised.jpg bytes:", os.path.getsize(os.path.join(OUT, "gif_disguised.jpg")))

# 5) WebP 改名 .png
webp = Image.new("RGB", (60, 60), (0, 128, 0))
webp.save(os.path.join(OUT, "webp_disguised.png"), "WEBP")
print("webp_disguised.png bytes:", os.path.getsize(os.path.join(OUT, "webp_disguised.png")))

# 6) 0 字节
open(os.path.join(OUT, "empty.jpg"), "wb").close()

# 7) 无鸟小图（合法 JPEG，AI 应返回 0 检测）
small = Image.new("RGB", (320, 240), (230, 235, 240))
small.save(os.path.join(OUT, "nobird.jpg"), "JPEG", quality=90)

# 8) 小 PNG
small.save(os.path.join(OUT, "tiny.png"), "PNG")

print("ALL DONE")
