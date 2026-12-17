# -*- coding: utf-8 -*-
"""服务配置：模型路径、输入尺寸、阈值等。均可通过环境变量覆盖。"""
import os
from pathlib import Path

# ai-service 目录（app/ 的上一级）
BASE_DIR = Path(__file__).resolve().parent.parent


def _env(key, default):
    return os.getenv(key, default)


def _env_int(key, default):
    try:
        return int(os.getenv(key, default))
    except (TypeError, ValueError):
        return default


def _env_float(key, default):
    try:
        return float(os.getenv(key, default))
    except (TypeError, ValueError):
        return default


class Settings:
    # 两个模型 + 类别映射，路径相对 ai-service 目录（可用绝对路径覆盖）
    det_model = _env("DET_MODEL", "models/bird_det.onnx")
    cls_model = _env("CLS_MODEL", "models/bird_cls_top100.onnx")
    class_names_path = _env("CLASS_NAMES", "models/class_names.json")

    # 输入尺寸必须和训练/导出时的 imgsz 一致
    det_imgsz = _env_int("DET_IMGSZ", 640)   # 检测模型输入
    cls_imgsz = _env_int("CLS_IMGSZ", 224)   # 分类模型输入

    # 阈值
    conf_thresh = _env_float("CONF_THRESH", 0.25)  # 检测置信度阈值
    iou_thresh = _env_float("IOU_THRESH", 0.45)    # NMS IoU 阈值

    model_version = _env("MODEL_VERSION", "self-trained-v1")


settings = Settings()


def resolve(path: str) -> Path:
    """相对路径基于 ai-service 目录解析，绝对路径原样返回。"""
    p = Path(path)
    return p if p.is_absolute() else BASE_DIR / p
