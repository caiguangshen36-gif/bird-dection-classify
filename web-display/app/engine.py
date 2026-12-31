# -*- coding: utf-8 -*-
"""两阶段推理引擎：检测（找鸟）→ 裁剪 → 分类（认种）。"""
import json
import logging

import numpy as np

from .config import resolve, settings
from .processing import (
    letterbox,
    hwc_to_nchw_float,
    classify_preprocess,
    to_probs,
    decode_detections,
    rescale_boxes,
    clip_boxes,
    expand_box,
)

logger = logging.getLogger("bird.ai")


def _load_class_names(path):
    """加载类别映射（make_class_names.py 生成的 json）。"""
    p = resolve(path)
    if not p.exists():
        logger.warning("[类别] 映射文件不存在：%s（可用 make_class_names.py 生成）", p)
        return []
    try:
        data = json.loads(p.read_text(encoding="utf-8"))
        return data if isinstance(data, list) else []
    except (OSError, ValueError):
        logger.warning("[类别] 映射文件解析失败：%s", p)
        return []


class OnnxModel:
    """封装一个 ONNX 模型的加载与推理；文件缺失时不崩溃，只告警。"""

    def __init__(self, name, model_path):
        import onnxruntime as ort
        self.name = name
        self.path = resolve(model_path)
        self.session = None
        self.input_name = None
        if not self.path.exists():
            logger.warning("[%s] 模型文件不存在：%s", name, self.path)
            return
        self.session = ort.InferenceSession(str(self.path), providers=["CPUExecutionProvider"])
        self.input_name = self.session.get_inputs()[0].name
        logger.info("[%s] 已加载：%s", name, self.path)

    @property
    def loaded(self):
        return self.session is not None

    def run(self, tensor):
        if not self.loaded:
            raise RuntimeError(f"{self.name}模型未加载")
        return self.session.run(None, {self.input_name: tensor})[0]


class TwoStageEngine:
    def __init__(self, s=settings):
        self.settings = s
        self.det = OnnxModel("检测", s.det_model)
        self.cls_models = {
            key: OnnxModel(f"分类-{key}", cfg["path"])
            for key, cfg in s.cls_models.items()
        }
        self.class_names = _load_class_names(s.class_names_path)

    @property
    def default_cls_key(self):
        key = self.settings.default_cls_model
        return key if key in self.cls_models else next(iter(self.cls_models))

    def cls_model_meta(self):
        """返回每个分类模型的元信息（用于 /models 接口展示）。"""
        return [
            {
                "key": key,
                "version": cfg["version"],
                "imgsz": cfg["imgsz"],
                "expand": cfg["expand"],
                "loaded": self.cls_models[key].loaded,
            }
            for key, cfg in self.settings.cls_models.items()
        ]

    def cls_version(self, key):
        return self.settings.cls_models[key]["version"]

    def predict(self, rgb, cls_key=None):
        """rgb: HWC uint8 原图（RGB）。cls_key 选择分类模型（缺省用默认）。

        返回 (detections, model_version)：detections 为
        [{classId, speciesName, confidence, bbox, ...}, ...]。
        """
        key = cls_key or self.default_cls_key
        if key not in self.cls_models:
            raise RuntimeError("未知分类模型：" + str(key))
        cls = self.cls_models[key]
        cfg = self.settings.cls_models[key]

        missing = [m.name for m in (self.det, cls) if not m.loaded]
        if missing:
            raise RuntimeError("缺少模型文件：" + "、".join(missing) + "（详见 web-platform/docs/项目文档/训练操作书.md）")

        h, w = rgb.shape[:2]
        s = self.settings
        imgsz = cfg["imgsz"]
        expand = cfg["expand"]

        # ① 检测：BGR letterbox -> 推理 -> 解码/NMS -> 还原到原图坐标
        bgr = rgb[..., ::-1]
        padded, ratio, (left, top) = letterbox(bgr, (s.det_imgsz, s.det_imgsz))
        det_in = hwc_to_nchw_float(padded)[None]
        det_out = self.det.run(det_in)
        xyxy, det_conf = decode_detections(det_out, s.conf_thresh, s.iou_thresh)
        xyxy = clip_boxes(rescale_boxes(xyxy, ratio, left, top), w, h)

        # ② 逐个裁剪 -> 分类认种（crop 可按模型配置外扩，bbox 仍用原始检测框）
        detections = []
        for box, dconf in zip(xyxy, det_conf):
            crop_box = expand_box(box, expand, w, h) if expand > 0 else box
            x1, y1, x2, y2 = crop_box
            crop = rgb[int(round(y1)):int(round(y2)), int(round(x1)):int(round(x2))]
            if crop.size == 0 or crop.shape[0] < 2 or crop.shape[1] < 2:
                continue

            cls_in = classify_preprocess(crop, imgsz)
            out = cls.run(cls_in).reshape(-1)
            probs = to_probs(out)
            cls_id = int(probs.argmax())
            cls_conf = float(probs[cls_id])

            # 拒识：分类置信度低于阈值时不强报种名（闭集分类器必须选一类，低置信度往往
            # 意味着「这鸟不在 100 种里」或「难例」），标「未能确定」且 classId=-1（不高亮图鉴）。
            if cls_conf < self.settings.cls_conf_thresh:
                species_name = "未能确定"
                cls_id = -1
            else:
                species_name = self._species_name(cls_id)

            detections.append({
                "classId": cls_id,
                "speciesName": species_name,
                # 综合置信度 = 检测置信度 × 分类置信度（保留用于向后兼容，前端已不再展示）
                "confidence": round(float(dconf) * cls_conf, 4),
                # 检测置信度：框里是不是鸟、框得准不准；分类置信度：这只鸟是不是该物种
                "detConf": round(float(dconf), 4),
                "clsConf": round(cls_conf, 4),
                "bbox": {
                    "x1": round(float(box[0]), 2),
                    "y1": round(float(box[1]), 2),
                    "x2": round(float(box[2]), 2),
                    "y2": round(float(box[3]), 2),
                },
            })
        return detections, self.cls_version(key)

    def _species_name(self, idx):
        if 0 <= idx < len(self.class_names):
            info = self.class_names[idx]
            return info.get("cn") or info.get("common_name") or info.get("folder") or f"类别{idx}"
        return f"类别{idx}"
