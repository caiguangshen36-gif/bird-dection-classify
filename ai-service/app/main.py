# -*- coding: utf-8 -*-
"""鸟类检测与识别推理服务（自训练两阶段版）。

替换 bird-ai-service 的 mock：加载「检测 + 分类」两个 ONNX，
检测模型框出鸟，分类模型认种。对外接口 /predict /health /model-info 与旧版保持一致，
因此 Spring Boot 后端与 Vue 前端无需改动。
"""
import io
import logging
import time

import numpy as np
from fastapi import FastAPI, File, HTTPException, Query, UploadFile
from PIL import Image, ImageOps, UnidentifiedImageError
from pydantic import BaseModel, Field

from .config import settings
from .engine import TwoStageEngine

logging.basicConfig(level=logging.INFO, format="%(asctime)s %(levelname)s %(name)s: %(message)s")

app = FastAPI(title="鸟类检测与识别推理服务", version="0.2.0")

# 启动即加载两个模型（缺失只告警，不崩溃；/predict 会返回 503 提示缺哪个）
engine = TwoStageEngine()

# 输入防护（AI-01 / AI-02）：大小 / 格式 / 像素三重限制，防止直连 :8000 被大文件 / 解压炸弹 DoS
MAX_UPLOAD_BYTES = 10 * 1024 * 1024        # 10MB，与后端 multipart 限制一致
MAX_IMAGE_PIXELS = 20_000_000              # 2000 万像素，超限在解码前拒绝
ALLOWED_FORMATS = {"JPEG", "PNG"}
Image.MAX_IMAGE_PIXELS = MAX_IMAGE_PIXELS  # PIL 兜底，防解码炸弹


class BoundingBox(BaseModel):
    x1: float
    y1: float
    x2: float
    y2: float


class Detection(BaseModel):
    classId: int
    speciesName: str
    confidence: float = Field(ge=0, le=1)
    detConf: float = Field(ge=0, le=1)
    clsConf: float = Field(ge=0, le=1)
    bbox: BoundingBox


class PredictResponse(BaseModel):
    success: bool
    imageWidth: int
    imageHeight: int
    inferenceTimeMs: int
    modelVersion: str
    detections: list[Detection]


@app.get("/health")
def health():
    return {
        "status": "UP",
        "modelVersion": settings.model_version,
        "detModelLoaded": engine.det.loaded,
        "clsModels": {key: model.loaded for key, model in engine.cls_models.items()},
        "classCount": len(engine.class_names),
    }


@app.get("/model-info")
def model_info():
    classes = [
        {
            "classId": c.get("index", i),
            "speciesName": c.get("cn") or c.get("common_name") or c.get("folder", "?"),
            "englishName": c.get("common_name"),
            "scientificName": c.get("sn"),
            "description": c.get("description"),
        }
        for i, c in enumerate(engine.class_names)
    ]
    return {
        "modelVersion": settings.model_version,
        "runtime": "onnxruntime-cpu",
        "inputSize": settings.det_imgsz,
        "classes": classes,
    }


@app.get("/models")
def models():
    """列出检测模型与所有分类模型及其加载状态（供管理端展示/切换用）。"""
    return {
        "detection": {"loaded": engine.det.loaded},
        "default": engine.default_cls_key,
        "classification": engine.cls_model_meta(),
    }


@app.post("/predict", response_model=PredictResponse)
async def predict(
        file: UploadFile = File(...),
        cls_model: str = Query(settings.default_cls_model, alias="clsModel")):
    if cls_model not in engine.cls_models:
        raise HTTPException(status_code=400, detail="未知分类模型：" + cls_model)

    content = await file.read()
    if not content:
        raise HTTPException(status_code=400, detail="请上传图片")
    if len(content) > MAX_UPLOAD_BYTES:
        raise HTTPException(status_code=413, detail="图片文件不能超过 10MB")

    try:
        with Image.open(io.BytesIO(content)) as im:
            if im.format not in ALLOWED_FORMATS:
                raise HTTPException(status_code=415, detail="仅支持 JPG/PNG 格式")
            # 在解码前按头部尺寸拒绝，避免解压炸弹先吃满内存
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
        detections, model_version = engine.predict(rgb, cls_model)
    except RuntimeError as exc:
        raise HTTPException(status_code=503, detail=str(exc)) from exc
    inference_ms = int((time.perf_counter() - t0) * 1000)

    return PredictResponse(
        success=True,
        imageWidth=w,
        imageHeight=h,
        inferenceTimeMs=inference_ms,
        modelVersion=model_version,
        detections=[Detection(**d) for d in detections],
    )
