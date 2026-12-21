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
from fastapi import FastAPI, File, HTTPException, UploadFile
from PIL import Image, ImageOps, UnidentifiedImageError
from pydantic import BaseModel, Field

from .config import settings
from .engine import TwoStageEngine

logging.basicConfig(level=logging.INFO, format="%(asctime)s %(levelname)s %(name)s: %(message)s")

app = FastAPI(title="鸟类检测与识别推理服务", version="0.2.0")

# 启动即加载两个模型（缺失只告警，不崩溃；/predict 会返回 503 提示缺哪个）
engine = TwoStageEngine()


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
        "clsModelLoaded": engine.cls.loaded,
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


@app.post("/predict", response_model=PredictResponse)
async def predict(file: UploadFile = File(...)):
    content = await file.read()
    if not content:
        raise HTTPException(status_code=400, detail="请上传图片")

    try:
        with Image.open(io.BytesIO(content)) as im:
            im = ImageOps.exif_transpose(im)  # 手机照片按 EXIF 摆正
            im = im.convert("RGB")
            rgb = np.asarray(im)
    except (UnidentifiedImageError, OSError, ValueError) as exc:
        raise HTTPException(status_code=400, detail="上传文件不是有效图片") from exc

    h, w = rgb.shape[:2]
    if w <= 0 or h <= 0:
        raise HTTPException(status_code=400, detail="图片尺寸无效")

    t0 = time.perf_counter()
    try:
        detections = engine.predict(rgb)
    except RuntimeError as exc:
        raise HTTPException(status_code=503, detail=str(exc)) from exc
    inference_ms = int((time.perf_counter() - t0) * 1000)

    return PredictResponse(
        success=True,
        imageWidth=w,
        imageHeight=h,
        inferenceTimeMs=inference_ms,
        modelVersion=settings.model_version,
        detections=[Detection(**d) for d in detections],
    )
