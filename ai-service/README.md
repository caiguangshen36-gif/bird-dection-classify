# ai-service —— 真实两阶段推理服务（自训练模型版）

替换掉 `bird-ai-service` 的 mock 版本：真正加载「检测 + 分类」两个 ONNX 跑推理。

```
POST /predict     上传图片 → 检测找鸟框 → 逐个裁剪分类认种 → 返回 detections
GET  /health      健康检查 + 模型加载状态
GET  /model-info  模型版本 + 类别列表（来自 class_names.json）
```

## 目录结构

```
ai-service/
├── app/
│   ├── main.py         # FastAPI 接口
│   ├── engine.py       # 两阶段推理编排
│   ├── processing.py   # 预处理/后处理（对齐 ultralytics）
│   └── config.py       # 配置（环境变量可覆盖）
├── models/
│   ├── bird_det.onnx         # 【你训好后放入】检测模型
│   ├── bird_cls_top100.onnx  # 【你训好后放入】分类模型
│   └── class_names.json      # 【make_class_names.py 生成】索引→名称映射
└── requirements.txt
```

## 快速开始

```powershell
# 1) 装依赖（建议用虚拟环境）
py -3 -m venv .venv
.\.venv\Scripts\python -m pip install -r requirements.txt

# 2) 把训练导出的两个 onnx 和 class_names.json 放进 models/

# 3) 启动
.\.venv\Scripts\python -m uvicorn app.main:app --host 127.0.0.1 --port 8000
```

## 自测

```powershell
# 健康检查（会显示两个模型是否已加载）
curl http://127.0.0.1:8000/health

# 类别列表
curl http://127.0.0.1:8000/model-info

# 推理一张图
curl -X POST http://127.0.0.1:8000/predict -F "file=@你的鸟图.jpg"
```

模型缺失时 `/health` 仍返回 `UP`，但 `/predict` 会返回 503 并写明缺哪个模型文件。

## 环境变量（可选覆盖）

| 变量 | 默认 | 说明 |
|---|---|---|
| `DET_MODEL` | `models/bird_det.onnx` | 检测模型路径 |
| `CLS_MODEL` | `models/bird_cls_top100.onnx` | 分类模型路径 |
| `CLASS_NAMES` | `models/class_names.json` | 类别映射 |
| `DET_IMGSZ` | `640` | 检测输入尺寸，**必须等于导出时 imgsz** |
| `CLS_IMGSZ` | `224` | 分类输入尺寸，**必须等于训练/导出时 imgsz** |
| `CONF_THRESH` | `0.25` | 检测置信度阈值 |
| `IOU_THRESH` | `0.45` | NMS IoU 阈值 |
| `MODEL_VERSION` | `self-trained-v1` | 模型版本标识 |

## 两个关键口径（论文里要写清）

1. **综合置信度** = 检测置信度 × 分类置信度（`engine.py` 里 `round(dconf * cls_conf, 4)`）。想改成只用分类置信度，删掉 `* dconf` 即可。
2. **classId 用分类模型的物种索引**（0~99），不是检测模型的「bird=0」。`classId` 与 `class_names.json` 的 `index` 一一对应。

## 对接现有后端

不改任何后端/前端代码，只需让后端配置指向本服务：

```
AI_SERVICE_URL=http://127.0.0.1:8000   # 本地直连时
```

后端 `AiInferenceClient` 已按 `detections[{classId, speciesName, confidence, bbox}]` 解析，本服务返回结构与其一致。
