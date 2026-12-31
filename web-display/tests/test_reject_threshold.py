# -*- coding: utf-8 -*-
"""拒识阈值逻辑单元测试（不加载真实模型，用假模型驱动 engine.predict 全链路）。

运行（复用 ai-service/.venv 或 web-display/.venv）：
    .venv/Scripts/python tests/test_reject_threshold.py
"""
import sys
from pathlib import Path
from types import SimpleNamespace

import numpy as np

ROOT = Path(__file__).resolve().parent.parent
sys.path.insert(0, str(ROOT))

import app.engine as engine_mod  # noqa: E402
from app.engine import TwoStageEngine  # noqa: E402


class _StubOnnxModel:
    """替换 OnnxModel，避免加载真实 ONNX 模型（约 122MB）。"""

    def __init__(self, name, path):
        self.name = name
        self.loaded = True

    def run(self, tensor):
        raise NotImplementedError


engine_mod.OnnxModel = _StubOnnxModel


class FakeDet:
    """检测模型：letterbox(640) 空间一个 200×200 框，conf 0.9。"""

    loaded = True
    name = "检测"

    def run(self, tensor):
        # (1, 4+nc, N)，nc=1：cx, cy, w, h, score
        return np.array([[[320.0], [320.0], [200.0], [200.0], [0.9]]], dtype=np.float32)


class FakeCls:
    """分类模型：输出一个非负且和≈1 的向量，top1 在 index 3，值为 top_conf。"""

    loaded = True
    name = "分类-v2"

    def __init__(self, top_conf):
        self.top_conf = top_conf

    def run(self, tensor):
        n = 100
        vec = np.full((1, n), (1.0 - self.top_conf) / (n - 1), dtype=np.float32)
        vec[0, 3] = self.top_conf
        return vec  # 已 softmax 化，to_probs 会直接采用


def _build_engine(cls_conf):
    """每个引擎用独立的 settings（不污染全局单例）。"""
    s = SimpleNamespace(
        det_imgsz=640,
        conf_thresh=0.25,
        iou_thresh=0.45,
        cls_conf_thresh=0.3,  # 与 config.py 默认一致
        det_model="unused",
        class_names_path="models/class_names.json",
        default_cls_model="v2",
        cls_models={"v2": {"path": "unused", "imgsz": 320, "expand": 0.15,
                           "version": "self-trained-v2"}},
    )
    eng = TwoStageEngine(s=s)
    eng.det = FakeDet()
    eng.cls_models = {"v2": FakeCls(cls_conf)}
    return eng


def main():
    rgb = np.full((320, 320, 3), 128, dtype=np.uint8)

    # 情形 1：分类置信度 0.15 < 0.3 → 拒识
    eng = _build_engine(0.15)
    dets, _ = eng.predict(rgb, "v2")
    assert len(dets) == 1, dets
    d = dets[0]
    assert d["classId"] == -1, d
    assert d["speciesName"] == "未能确定", d
    print("PASS 低置信度拒识   classId=%s speciesName=%s clsConf=%s" % (
        d["classId"], d["speciesName"], d["clsConf"]))

    # 情形 2：分类置信度 0.9 >= 0.3 → 正常报种名
    eng = _build_engine(0.9)
    dets, _ = eng.predict(rgb, "v2")
    d = dets[0]
    assert d["classId"] == 3, d
    assert d["speciesName"] == eng.class_names[3]["cn"], d
    print("PASS 高置信度正常   classId=%s speciesName=%s clsConf=%s" % (
        d["classId"], d["speciesName"], d["clsConf"]))

    print("全部通过")


if __name__ == "__main__":
    main()
