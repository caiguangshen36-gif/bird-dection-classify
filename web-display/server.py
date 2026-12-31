# -*- coding: utf-8 -*-
"""web-display 极简本地服务：托管 index.html + 本地推理（自包含，可整体拷贝分发）。

推理代码 vendored 到本目录的 app/（拷贝自 ai-service，口径一致：检测 BGR+letterbox、
分类 RGB+center-crop、输出已 sigmoid/softmax），模型放在 models/，不依赖 ai-service 目录。

一条命令启动（或双击 run.bat，首次会自动建 .venv 并安装依赖）：
    .venv/Scripts/python server.py

无需 Docker / MySQL / Spring Boot 后端 / Vue 前端。
"""
import io
import os
import sys
import threading
import time
from pathlib import Path

import numpy as np
from fastapi import FastAPI, File, HTTPException, Query, UploadFile
from fastapi.responses import FileResponse, Response
from fastapi.staticfiles import StaticFiles
from PIL import Image, ImageOps, UnidentifiedImageError

# 自包含：推理代码在本地 app/ 包内（vendor 自 ai-service，勿改口径）
sys.path.insert(0, str(Path(__file__).resolve().parent))

from app.config import settings  # noqa: E402
from app.engine import TwoStageEngine  # noqa: E402

WEB_DIR = Path(__file__).resolve().parent

# 输入防护：与 ai-service/app/main.py 保持一致（大小/格式/像素三重限制）
MAX_UPLOAD_BYTES = 10 * 1024 * 1024        # 10MB
MAX_IMAGE_PIXELS = 20_000_000              # 2000 万像素
ALLOWED_FORMATS = {"JPEG", "PNG"}
Image.MAX_IMAGE_PIXELS = MAX_IMAGE_PIXELS

# 只加载需要的模型：检测 bird_det_v2 + 分类 bird_cls_top100_v2（跳过未用的 v1 分类，
# 省一半分类模型的内存与启动时间）。settings.cls_models 是模块级单例，构造引擎前先收紧。
settings.cls_models = {"v2": settings.cls_models["v2"]}
settings.default_cls_model = "v2"

engine = TwoStageEngine()

# 推理并发上限：CPU 密集推理放进线程池后，限制同时推理个数，避免多请求打满 CPU。
MAX_CONCURRENT_INFERENCE = int(os.getenv("MAX_CONCURRENT_INFERENCE", "2"))
_inference_slots = threading.Semaphore(MAX_CONCURRENT_INFERENCE)

app = FastAPI(title="鸟类检测与识别（极简演示）", version="1.0.0")

DEFAULT_CLS = "v2"  # 需求指定：分类识别用 bird_cls_top100_v2.onnx（imgsz=320、外扩 15%）

# 静态挂载示例图（images/species/xxx.jpg）。目录缺失也先建出来，避免挂载失败（缺图时前端 onerror 兜底）。
IMAGES_DIR = WEB_DIR / "images"
IMAGES_DIR.mkdir(parents=True, exist_ok=True)
app.mount("/images", StaticFiles(directory=str(IMAGES_DIR)), name="images")


@app.get("/")
def index():
    return FileResponse(WEB_DIR / "index.html")


@app.get("/.well-known/appspecific/com.chrome.devtools.json", include_in_schema=False)
def chrome_devtools_probe():
    """静默 Chrome DevTools 的探测请求，避免日志里刷 404。"""
    return Response(status_code=204)


@app.get("/logo-bird.png", include_in_schema=False)
def logo():
    return FileResponse(WEB_DIR / "logo-bird.png")


@app.get("/api/health")
def health():
    return {
        "status": "UP",
        "detModelLoaded": engine.det.loaded,
        "clsModels": {key: model.loaded for key, model in engine.cls_models.items()},
        "classCount": len(engine.class_names),
    }


@app.get("/api/class_names")
def class_names():
    """返回鸟类图鉴名录（即 ai-service/models/class_names.json 的 100 种）。"""
    return {"classes": engine.class_names}


@app.post("/api/predict")
def predict(
        file: UploadFile = File(...),
        clsModel: str = Query(DEFAULT_CLS)):
    """同步端点：FastAPI 会把 def 端点放入线程池执行，避免 CPU 密集推理阻塞事件循环。

    （原 async def + 同步推理会卡死事件循环，推理期间 /api/health 等全部请求假死。）
    """
    if clsModel not in engine.cls_models:
        raise HTTPException(status_code=400, detail="未知分类模型：" + clsModel)

    content = file.file.read()
    if not content:
        raise HTTPException(status_code=400, detail="请上传图片")
    if len(content) > MAX_UPLOAD_BYTES:
        raise HTTPException(status_code=413, detail="图片文件不能超过 10MB")

    try:
        with Image.open(io.BytesIO(content)) as im:
            if im.format not in ALLOWED_FORMATS:
                raise HTTPException(status_code=415, detail="仅支持 JPG/PNG 格式")
            if im.width * im.height > MAX_IMAGE_PIXELS:
                raise HTTPException(status_code=400, detail="图片像素过大")
            im = ImageOps.exif_transpose(im)  # 手机照片按 EXIF 摆正
            im = im.convert("RGB")
            rgb = np.asarray(im)
    except Image.DecompressionBombError:
        raise HTTPException(status_code=400, detail="图片像素过大")
    except (UnidentifiedImageError, OSError, ValueError) as exc:
        raise HTTPException(status_code=400, detail="上传文件不是有效图片") from exc

    h, w = rgb.shape[:2]
    if w <= 0 or h <= 0:
        raise HTTPException(status_code=400, detail="图片尺寸无效")

    t0 = time.perf_counter()
    try:
        # 限并发：占满时阻塞在线程池线程里（而非事件循环），不影响接新请求
        with _inference_slots:
            detections, model_version = engine.predict(rgb, clsModel)
    except RuntimeError as exc:
        raise HTTPException(status_code=503, detail=str(exc)) from exc
    inference_ms = int((time.perf_counter() - t0) * 1000)

    return {
        "success": True,
        "imageWidth": w,
        "imageHeight": h,
        "inferenceTimeMs": inference_ms,
        "modelVersion": model_version,
        "detections": detections,
    }


if __name__ == "__main__":
    import uvicorn
    uvicorn.run(app, host="127.0.0.1", port=8000)
