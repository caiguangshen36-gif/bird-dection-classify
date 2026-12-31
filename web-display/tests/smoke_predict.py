# -*- coding: utf-8 -*-
"""真实模型冒烟测试：导入 server（加载真实模型）后直接调用 predict 端点。

验证 async→def 改造后 /api/predict 仍能正常跑通（file.file.read + 信号量 + 真实推理），
同时顺带观察随机噪声图是否触发拒识（classId=-1 / speciesName=未能确定）。

运行：.venv/Scripts/python tests/smoke_predict.py  （首次加载模型约需几十秒）
"""
import io
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
sys.path.insert(0, str(ROOT))

import numpy as np  # noqa: E402
from PIL import Image  # noqa: E402
from starlette.datastructures import UploadFile  # noqa: E402

import server  # noqa: E402  导入即加载真实模型（较慢）

buf = io.BytesIO()
Image.fromarray(np.random.randint(0, 255, (480, 640, 3), dtype=np.uint8)).save(buf, "PNG")
buf.seek(0)
uf = UploadFile(file=buf, filename="smoke.png")

res = server.predict(file=uf, clsModel="v2")
assert res["success"] is True, res

names = [d["speciesName"] for d in res["detections"]]
print("冒烟通过：success=%s image=%dx%d detections=%d inference=%sms model=%s" % (
    res["success"], res["imageWidth"], res["imageHeight"],
    len(res["detections"]), res["inferenceTimeMs"], res["modelVersion"]))
if names:
    print("检测结果：", names)
