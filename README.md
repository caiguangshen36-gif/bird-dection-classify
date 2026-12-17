# web-platform —— 自训练模型版鸟类识别系统（独立 Web 项目）

> 一个不依赖同事两个 onnx 的完整 Web 项目：自己训练「检测 + 分类」两个模型，
> 复用 Vue3 + Spring Boot + FastAPI 三层代码，AI 服务用真实推理替换 mock。
> 本目录自包含，不依赖根目录其他文件。

## 目录结构

```
web-platform/
├── README.md                # 本文件（索引）
├── 开发流程书.md              # 开发流程、技术栈、阶段计划、接口约定
├── 训练操作书.md              # GPU 机器上训练两个模型的操作手册
├── docker-compose.yml       # 一键编排 mysql + ai + backend
├── .env.example             # 环境变量模板
├── frontend/                # Vue3 前端（复制自 bird-detection-frontend，需 npm install）
├── backend/                 # Spring Boot 后端（复制自 bird-detection-backend，需 mvn 构建）
├── ai-service/              # FastAPI 两阶段推理服务（真实加载两个 ONNX）
│   ├── app/
│   └── models/              # 放 bird_det.onnx / bird_cls_top100.onnx / class_names.json
└── train/                   # 训练脚本 + 鸟种名称文件（在 GPU 机器上用）
```

## 快速开始

1. **只跑 AI 服务**：见 `ai-service/README.md`。
2. **本地全链路**：依次启动 MySQL → `ai-service`（uvicorn）→ `backend`（mvn）→ `frontend`（npm run dev）。
3. **Docker**：`cp .env.example .env` 填好后 `docker compose up -d --build`。

## 阅读顺序

- 先读《开发流程书》：了解架构、要改哪些代码、按什么顺序推进。
- 训练环节照《训练操作书》：在 GPU 机器上把两个模型训出来、导出 ONNX、拷回本机。
