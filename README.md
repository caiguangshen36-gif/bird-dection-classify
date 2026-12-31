# web-platform —— 自训练模型版鸟类识别系统（独立 Web 项目）

> 一个不依赖同事两个 onnx 的完整 Web 项目：自己训练「检测 + 分类」两个模型，
> 复用 Vue3 + Spring Boot + FastAPI 三层代码，AI 服务用真实推理替换 mock。
> 本目录自包含，不依赖根目录其他文件。

## 目录结构

```
web-platform/
├── README.md                # 本文件（快速启动索引）
├── 项目开发全景.md            # 集成总览：开发→训练→模型优化→bug优化 全流程（文档入口）
├── CLAUDE.md                # 给 AI 的项目指引
├── docs/
│   └── 项目文档/             # 开发/训练/优化各阶段原始文档（详见《项目开发全景》索引）
├── docker-compose.yml       # 一键编排 mysql + ai + backend
├── .env.example             # 环境变量模板
├── frontend/                # Vue3 前端（生产走 Docker nginx 托管，开发走 npm）
├── backend/                 # Spring Boot 后端（复制自 bird-detection-backend，需 mvn 构建）
├── ai-service/              # FastAPI 两阶段推理服务（真实加载两个 ONNX）
│   ├── app/
│   └── models/              # 放 bird_det.onnx / bird_cls_top100.onnx / class_names.json
├── web-display/             # 极简自包含演示：单 FastAPI + 单页 + 鸟种图鉴，免 Docker/MySQL/Node/Java（双击 run.bat）
└── train/                   # 训练脚本 + 鸟种名称文件（在 GPU 机器上用）
```

## 快速开始

> 🚀 **只想快速看「上传图片 → 识别鸟种 → 鸟类图鉴」的效果、不想搭建整套环境？** 直接运行 **`web-display/run.bat`**（只需本机装有 Python 3.10+）：首次运行会自动建虚拟环境并安装依赖，然后浏览器打开 `http://127.0.0.1:8000` 即可。免 Docker / MySQL / Java / Node。详情见 `web-display/README.md`。

### 前置要求

- **Docker Desktop**：跑 MySQL + AI 服务 + 后端。
- **Node.js ≥ 18**（带 npm）：仅本地开发调试前端时需要；Docker 一键启动时前端已进 compose（nginx 托管），无需 Node。
- **模型文件已就位**：`ai-service/models/` 下需有 `bird_det.onnx`、`bird_cls_top100.onnx`、`class_names.json`
  （三个文件由《训练操作书》训练/生成，需一并提交到仓库；缺失时 `/predict` 会返回 503）。

### 方式一：Docker 一键启动（推荐）

```bash
# 1. 克隆并进入
git clone https://github.com/caiguangshen36-gif/bird-dection-classify.git
cd bird-dection-classify

# 2. 准备环境变量（必填，无默认值）
cp .env.example .env
#    编辑 .env，填写 MYSQL_ROOT_PASSWORD / JWT_SECRET / ADMIN_PASSWORD 三个必填项
#    JWT_SECRET 至少 32 字节、禁止使用默认值；否则后端会拒绝启动

# 3. 一键启动 MySQL + AI 服务 + 后端 + 前端
docker compose up -d --build
```

浏览器打开 `http://localhost:5173`（前端由 nginx 托管，并把 `/api` 反代到后端），用你在 `.env` 里设置的 `ADMIN_USERNAME` / `ADMIN_PASSWORD` 登录。

> ⚠️ **安全提示**：仓库不再内置任何可用默认密钥/密码。`JWT_SECRET` 一旦泄露，攻击者可伪造任意用户（含 admin）的登录态完全接管系统；`MYSQL_ROOT_PASSWORD` / `ADMIN_PASSWORD` 同理。交给他人部署或联调演示前务必替换为随机值。

验证：
- 后端健康检查：`http://localhost:8080/api/health`
- AI 模型已加载：`curl http://localhost:8000/health`，`detModelLoaded` / `clsModelLoaded` 应为 `true`

### 启动后初始化鸟种图鉴

系统启动后 `species` 表为空，需要用管理员 token 调一次导入接口，把 AI 服务的 top100 类别灌进图鉴：

```bash
curl -X POST http://localhost:8080/api/admin/species/import \
  -H "Authorization: Bearer <管理员登录后拿到的 token>"
```

### 方式二：不用 Docker 手动启动（备选）

```bash
# AI 服务
cd ai-service
py -3 -m venv .venv && .venv/Scripts/python -m pip install -r requirements.txt
.venv/Scripts/python -m uvicorn app.main:app --port 8000

# 后端（需 Java 21 + Maven + 本地 MySQL，库名 bird_detection，Flyway 自动建表）
cd backend
mvn spring-boot:run

# 前端
cd frontend && npm install && npm run dev
```

只跑 AI 服务本身，见 `ai-service/README.md`。

## 阅读顺序

- 先读《项目开发全景》：一张图看清「开发 → 训练 → 模型优化 → bug 优化」全流程，再按需下钻到各阶段文档。
- 了解架构与接口：读《开发流程书》（`docs/项目文档/开发流程书.md`）。
- 训练环节：照《训练操作书》跑通最小链路，再参考《分类/检测模型训练全流程》看真实执行记录与踩坑。
- 模型迭代与 bug 留痕：读《模型优化训练策略》《优化记录与销账》（均在 `docs/项目文档/`）。
