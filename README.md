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

### 前置要求

- **Docker Desktop**：跑 MySQL + AI 服务 + 后端。
- **Node.js ≥ 18**（带 npm）：跑前端。前端没有进 `docker-compose.yml`，必须用 npm 单独启动。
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

# 3. 启动 MySQL + AI 服务 + 后端
docker compose up -d --build

# 4. 启动前端（另开一个终端）
cd frontend
npm install
npm run dev
```

浏览器打开 `http://localhost:5173`，用你在 `.env` 里设置的 `ADMIN_USERNAME` / `ADMIN_PASSWORD` 登录。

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

- 先读《开发流程书》：了解架构、要改哪些代码、按什么顺序推进。
- 训练环节照《训练操作书》：在 GPU 机器上把两个模型训出来、导出 ONNX、拷回本机。
