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
    # 检测模型 + 类别映射，路径相对 ai-service 目录（可用绝对路径覆盖）
    # 默认启用 v2 检测模型（yolo11m@640，背景误检 339→34、F1 +32 点）；
    # 如需回退 v1，设环境变量 DET_MODEL=models/bird_det.onnx。
    det_model = _env("DET_MODEL", "models/bird_det_v2.onnx")
    class_names_path = _env("CLASS_NAMES", "models/class_names.json")

    # 输入尺寸必须和训练/导出时的 imgsz 一致
    det_imgsz = _env_int("DET_IMGSZ", 640)   # 检测模型输入

    # 阈值
    conf_thresh = _env_float("CONF_THRESH", 0.25)  # 检测置信度阈值（低于则丢弃该框）
    iou_thresh = _env_float("IOU_THRESH", 0.45)    # NMS IoU 阈值
    # 分类拒识阈值：分类置信度低于此值不强报种名，标「未能确定」（classId=-1）。
    # 默认 0.3 偏保守，最终值应在评测集上按「拒识比例 vs 误报率」曲线调。
    cls_conf_thresh = _env_float("CLS_CONF_THRESH", 0.3)

    model_version = _env("MODEL_VERSION", "self-trained-v1")

    # 分类模型注册表：key -> (模型文件, 输入尺寸, 裁剪外扩比例, 版本号)。
    # 每个分类模型的 imgsz 与 expand 必须与其训练/导出时的裁剪口径一致：
    #   v1：整图训练，推理贴框裁剪（无外扩），imgsz=224；
    #   v2：crop 训练（鸟身四周外扩 15% 保留少量背景），imgsz=320。
    # 切换分类模型时，imgsz 与 expand 随模型一起切换。
    cls_models = {
        "v1": {
            "path": _env("CLS_MODEL_V1", "models/bird_cls_top100.onnx"),
            "imgsz": _env_int("CLS_IMGSZ_V1", 224),
            "expand": _env_float("CLS_EXPAND_V1", 0.0),
            "version": "self-trained-v1",
        },
        "v2": {
            "path": _env("CLS_MODEL_V2", "models/bird_cls_top100_v2.onnx"),
            "imgsz": _env_int("CLS_IMGSZ_V2", 320),
            "expand": _env_float("CLS_EXPAND_V2", 0.15),
            "version": "self-trained-v2",
        },
    }
    # 未显式指定分类模型时使用的默认 key
    default_cls_model = _env("DEFAULT_CLS_MODEL", "v1")


settings = Settings()


def resolve(path: str) -> Path:
    """相对路径基于 ai-service 目录解析，绝对路径原样返回。"""
    p = Path(path)
    return p if p.is_absolute() else BASE_DIR / p
