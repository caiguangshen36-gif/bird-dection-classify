# web-display · 鸟类检测与识别极简演示（自包含，可整体拷贝分发）

一个不依赖整套「前端 + 后端 + 数据库 + AI 服务」的轻量演示页，只保留核心链路：

**选一张鸟图 → 点「开始识别」→ 原图画框 + 列出鸟种/置信度 + 图鉴高亮。**

整个文件夹是自包含的：推理代码、模型、页面都在里面，不依赖同仓库的 `ai-service/`。
把整个 `web-display/` 文件夹拷到别人电脑上，双击 `run.bat` 就能跑。

## 目录结构

```
web-display/
├── index.html          # 单页界面（识别 + 鸟类图鉴，侧边栏切换）
├── server.py           # 极简 FastAPI 服务：托管页面 + /api/predict 等接口
├── requirements.txt    # Python 依赖
├── run.bat             # 双击启动（首次自动建 .venv 并装依赖）
├── logo-bird.png       # 左上角图标
├── app/                # vendored 推理代码（config / engine / processing，拷贝自 ai-service）
└── models/             # v2 检测 + v2 分类模型 + class_names.json
    ├── bird_det_v2.onnx
    ├── bird_cls_top100_v2.onnx
    └── class_names.json
```

## 怎么跑

**双击 `run.bat`**，然后浏览器打开 <http://127.0.0.1:8000>。

首次运行会自动：
1. 创建本目录下的 `.venv` 虚拟环境；
2. `pip install -r requirements.txt`（需联网，onnxruntime / opencv-python 较大，约几分钟）。

> 环境要求：对方电脑装有 **Python 3.10+**（安装时勾选 "Add to PATH"）。其余依赖都自动装。
> 若本机同仓库下已有 `ai-service/.venv`（依赖已装好），`run.bat` 会直接复用、跳过安装。

命令行等价启动：

```bash
.venv/Scripts/python server.py
```

## 接口

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| GET | `/` | 返回 `index.html` |
| GET | `/api/health` | 模型加载状态 |
| GET | `/api/class_names` | 鸟类图鉴名录（100 种） |
| POST | `/api/predict?clsModel=v2` | 图片推理（`multipart/form-data`，字段 `file`） |

## 说明

- 只内置 **v2 组合**：检测 `bird_det_v2.onnx`（imgsz=640）+ 分类 `bird_cls_top100_v2.onnx`
  （imgsz=320、鸟身外扩 15%），即当前默认最佳组合；v1 模型未复制，以减小体积。
- 推理口径（检测 BGR+letterbox、分类 RGB+center-crop、输出已 sigmoid/softmax）与 ai-service
  完全一致，`app/` 内代码勿随意改动。
- 端口默认 `8000`，如被占用，改 `server.py` 末尾 `uvicorn.run(... port=8000)`。
- 模型文件较大（约 122MB），拷贝/打包时请留意体积。
