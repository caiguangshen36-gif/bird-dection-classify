# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## What this is

A self-contained web project (bird detection + species recognition) built on self-trained YOLO models. It does NOT depend on the sibling `bird-detection-frontend` / `bird-detection-backend` / `bird-ai-service` directories at the repo root — those are the older copies this project was forked from and are kept only for reference.

Three layers, each in its own subdirectory:

```
Vue3 frontend (frontend/)  ──REST /api/**──▶  Spring Boot backend (backend/)  ──POST /predict──▶  FastAPI ai-service (ai-service/)
                                                      │
                                                      ├── MySQL (Flyway-managed schema, recognition records + species catalog)
                                                      └── local uploads/ (stored images)
```

The AI service is a **two-stage inference pipeline**: a single-class detection model (`bird_det.onnx`) boxes every bird, then each crop is fed to a top-100 classification model (`bird_cls_top100.onnx`) to name the species. This is the only layer that is "new"; the frontend and backend are reused essentially unchanged.

Before writing code, read the authoritative docs (in Chinese):
- `项目开发全景.md` — 集成总览：开发→训练→模型优化→bug优化 全流程时间线 + 各文档索引（先读这个）。
- `README.md` — index and quick start.
- `docs/项目文档/开发流程书.md` — architecture, the `/predict` contract, phase plan, per-layer change list.
- `docs/项目文档/训练操作书.md` — GPU training workflow for both models (ultralytics / YOLO), ONNX export, `class_names.json` generation.
- `docs/项目文档/模型优化训练策略.md` — 分类模型迭代策略（v1/v2）、held-out 测试集、评测趋势记录。
- `docs/项目文档/优化记录与销账.md` — bug 留痕台账（清单表 + 销账流水）。
- `ai-service/README.md`, `backend/README.md` — layer-specific run instructions and API details.
- `test_port/test--ver2.0/项目客观评审与优化基准.md` — objective review + prioritized fix baseline (the "optimize against this" doc).
- `test_port/test--ver2.0/鸟类检测识别平台测试优化报告-ver2.0.md` — latest audit (defects with repro evidence, incl. a verified JWT-forgery hole).
- `test_port/test--ver1.0/鸟类检测识别平台测试优化报告.md` — prior QA round (76 API + 40 UI cases); several of its bugs are now fixed.

## Commands

### Full stack (Docker, easiest)
```bash
cp .env.example .env          # fill in secrets
docker compose up -d --build  # mysql + ai + backend + frontend（前端 nginx 托管静态 + 反代 /api）
```
MySQL data persists in volume `bird_mysql_data`, uploads in `bird_uploads`.

### ai-service (FastAPI, CPU inference)
```bash
cd ai-service
py -3 -m venv .venv
.venv/Scripts/python -m pip install -r requirements.txt
.venv/Scripts/python -m uvicorn app.main:app --host 127.0.0.1 --port 8000
```
Model files must be placed in `ai-service/models/` before `/predict` works (see "Key contracts" below).

### backend (Spring Boot 3, Java 21, Maven)
```bash
cd backend
mvn clean test                    # unit/integration tests run on in-memory H2 (profile "test")
mvn -Dtest=AiInferenceClientTest test   # single test class
mvn spring-boot:run               # needs MySQL up; Flyway auto-migrates on startup
```
Backend is at `http://localhost:8080`, health check `GET /api/health`. Tests use `application-test.yml` (H2, `ddl-auto=create-drop`, Flyway disabled).

### frontend (Vue 3 + Vite)
```bash
cd frontend
npm install
npm run dev      # dev server on :5173, proxies /api → http://localhost:8080
npm run build    # production build
```
> Docker 部署时前端由 compose 的 `frontend` 服务托管（nginx 静态 + 反代 `/api`），无需 npm；`npm run dev` 仅本地热更新开发用。

### train/ (run on a GPU machine, not this one)
Helper scripts for dataset prep and training; all invoked with `python <script>.py`, args documented in `docs/项目文档/训练操作书.md`:
- `auto_label.py` — auto-label bird boxes with a COCO-pretrained YOLO.
- `copy_birds_by_excel.py` — copy class folders per an Excel species list.
- `split_train_val.py` — split class folders into train/val.
- `train_classify.py` — train the classification model (wraps `yolo classify train`).
- `make_class_names.py` — generate `class_names.json` from dataset folder order + Excel.

## Key contracts and gotchas

The single most important invariant: **the `/predict` response shape is fixed**, and that is what lets the frontend and backend stay untouched. `backend`'s `AiInferenceClient` parses it with `@JsonIgnoreProperties(ignoreUnknown=true)`, so extra fields are tolerated but the required fields must not change:

```json
{ "success": true, "imageWidth": 1920, "imageHeight": 1080, "inferenceTimeMs": 312,
  "modelVersion": "self-trained-v1",
  "detections": [ { "classId": 3, "speciesName": "白鹭", "confidence": 0.88,
                    "bbox": { "x1": 420, "y1": 180, "x2": 820, "y2": 760 } } ] }
```

- `classId` is the **classification model's species index (0–99)**, NOT the detection model's `bird=0`. It must line up with the `index` field in `class_names.json`.
- `confidence` is the **product** `det_conf × cls_conf` (see `ai-service/app/engine.py`). Changing this definition changes the "口径" that the thesis/statistics rely on — document it if you do.
- Model files (`bird_det.onnx`, `bird_cls_top100.onnx`, `class_names.json`) are **committed to the repo** (~108 MB total; added in commit `dc8c92a`). `/health` returns UP even when models are missing, but `/predict` returns 503 naming the missing file.
- **v2 分类模型已就位，可后台切换**：`bird_cls_top100_v2.onnx`（yolo11m-cls @ imgsz=320，crop 训练、鸟身外扩 15%）在 held-out 测试集 top1 72.48%（v1=64.40%）。两个分类模型在 `ai-service/app/config.py` 的 `cls_models` 注册表里定义（各自的 `imgsz` 与 `expand`），`/predict` 通过 `?clsModel=v1|v2` 选择；后端把当前激活的模型持久化在 `cls_model` 表（Flyway V6，V7 加 `active_flag` 单活约束并**默认激活 v2**），管理员可在前端「模型管理」页手动切换（切换前校验目标模型已加载）。
- **v2 检测模型已导出（未默认启用）**：`bird_det_v2.onnx`（yolo11m @ imgsz=640，单类 bird，训练数据对齐推理场景）已导出到 `ai-service/models/`（80.4 MB），场景评测背景误检 339 → 34（-90%）、F1 0.5253 → 0.8454（+32 点）。v1 的 `bird_det.onnx` 保留未覆盖；`config.py` 的 `det_model` 默认仍指向 `models/bird_det.onnx`，如需切换设 `DET_MODEL=models/bird_det_v2.onnx`（imgsz 均为 640，无需改 `DET_IMGSZ`）。
- **Input sizes must match**: 每个分类模型的 `imgsz` / `expand` 与其训练/导出口径绑定（`config.py` 的 `cls_models`：v1=224/无外扩，v2=320/15%），切换分类模型时二者随模型一起切换；检测模型的 `DET_IMGSZ`（默认 640）同样必须与训练/导出一致。不匹配会悄悄掉精度。
- **Color space is asymmetric**: detection preprocesses BGR + letterbox (pad 114), classification preprocesses RGB + center-crop. See `ai-service/app/processing.py` — it was verified against ultralytics 8.4.115 and should not be "simplified" casually.
- **Detection output is already sigmoid'd** and **classification output is already softmax'd** (verified empirically — `decode_detections` must NOT apply sigmoid again, `to_probs` must NOT softmax an already-probability vector). Don't "fix" this by adding a sigmoid/softmax pass.

## Security & hardening gotchas (verified by the test--ver2.0 audit)

These are the things most likely to bite if the system is ever run beyond localhost. Read `test--ver2.0/项目客观评审与优化基准.md` for the full baseline.

- **🔴 Default JWT secret — ✅ 已修复 (2026-12-22)。** `app.jwt.secret` 现在**无默认值**（`${JWT_SECRET:}`），`docker-compose.yml` 用 `${JWT_SECRET:?}`（必填），`ProductionSecurityChecker` 已改为白名单豁免 `@Profile("!dev & !test")` —— 任何非 dev/test 环境未设置合法 `JWT_SECRET`（≥32 字节）都会拒绝启动；用旧默认密钥伪造 token 现在返回 401。
- **`/predict` input limits — ✅ 已修复 (2026-12-22)。** `ai-service/app/main.py` 现在强制 10MB 大小上限(413)、JPG/PNG 格式(415)、解码前 2000 万像素上限(400)；后端 `StorageService` 也在 `ImageIO.read` 前读头部尺寸拒绝 >2000 万像素（解压炸弹不再打穿后端）。
- **Dangerous bulk endpoint — ✅ 已修复 (2026-12-22)。** `DELETE /api/admin/species` (no `{id}`) now requires `?confirm=all` (frontend passes it too), otherwise returns 400 — no longer silently wipes the species catalog.
- **`recognize()` orphan records — ✅ 已修复 (2026-12-22)。** `RecognitionRecovery`（`ApplicationRunner`）在启动时把孤儿 `PROCESSING` 记录扫成 `FAILED`，推理中途崩溃不再让记录永远卡死。
- Default admin `admin` / `admin12345`、MySQL root 密码、`JWT_SECRET` 已**不再硬编码进 `.env.example`**（改为空值+必填）；切勿提交真实值。

## Backend architecture notes

- Package root `com.birdvision`, entry `BirdDetectionApplication` (excludes `UserDetailsServiceAutoConfiguration`; auth is custom JWT, not Spring's UserDetailsService).
- Domain packages mirror the feature split: `auth`, `user`, `recognition` (record + detection result), `species`, `statistics`, `admin` (users/species/records/operation-log), `storage`, `ai` (the `/predict` client), `security` (JWT filter/service), `config` (security, admin bootstrap, prod-safety checker), `common` (uniform `ApiResponse` / error codes / exception handler).
- Schema is managed by **Flyway** (`src/main/resources/db/migration/V1…V6.sql`); Hibernate `ddl-auto` is `validate`. Never hand-edit the DB — add a new `V7__….sql` migration.
- Role model: `USER` / `ADMIN`. `ADMIN_PASSWORD` (env) only seeds the admin on first run. JWT is invalidated immediately on password change / account disable via `credentials_version`.
- `RecognitionService.applyPrediction` writes the record as `PROCESSING`, then `SUCCESS`/`FAILED`; the AI client deliberately does **not** retry (a read-timeout may mean the model already computed, and a retry would double-infer). Failed records can be retried manually via `POST /api/recognitions/{id}/retry`.

## Conventions

- Source comments and all docs are in **Chinese**; keep new doc comments consistent with that unless asked otherwise.
- The project is a graduation-project (毕设) demonstration system — prioritize a working, demonstrable main flow (login → upload → draw boxes → history) over production hardening.
- Default admin is `admin` / `admin12345` (dev only); never commit a real `JWT_SECRET`, `ADMIN_PASSWORD`, or `.env`.
- **Bug 优化留痕约定**：每次修复 bug 都按固定模板留痕到 `docs/项目文档/优化记录与销账.md` —— 记录「发现了哪些 bug（编号/级别/现象）→ 怎么发现（复现证据）→ 做出了怎样的优化调整 → 回归验证结果」，并同步更新该文档的「Bug 优化清单表」状态（✅已修复 / ⏳待优化已备份 / ➖不处理）。P2/P3 可先备份、后续再销账。
