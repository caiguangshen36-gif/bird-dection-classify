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

Before writing code, read the authoritative docs (all in this directory, in Chinese):
- `README.md` — index and quick start.
- `开发流程书.md` — architecture, the `/predict` contract, phase plan, per-layer change list.
- `训练操作书.md` — GPU training workflow for both models (ultralytics / YOLO), ONNX export, `class_names.json` generation.
- `模型优化训练策略.md` — 分类模型迭代策略（v1/v2）、held-out 测试集、评测趋势记录。
- `ai-service/README.md`, `backend/README.md` — layer-specific run instructions and API details.
- `test--ver2.0/项目客观评审与优化基准.md` — objective review + prioritized fix baseline (the "optimize against this" doc).
- `test--ver2.0/鸟类检测识别平台测试优化报告-ver2.0.md` — latest audit (defects with repro evidence, incl. a verified JWT-forgery hole).
- `test--ver1.0/鸟类检测识别平台测试优化报告.md` — prior QA round (76 API + 40 UI cases); several of its bugs are now fixed.

## Commands

### Full stack (Docker, easiest)
```bash
cp .env.example .env          # fill in secrets
docker compose up -d --build  # mysql + ai + backend; frontend still runs via npm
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

### train/ (run on a GPU machine, not this one)
Helper scripts for dataset prep and training; all invoked with `python <script>.py`, args documented in `训练操作书.md`:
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
- **v2 分类模型已就位，可后台切换**：`bird_cls_top100_v2.onnx`（yolo11m-cls @ imgsz=320，crop 训练、鸟身外扩 15%）在 held-out 测试集 top1 72.48%（v1=64.40%）。两个分类模型在 `ai-service/app/config.py` 的 `cls_models` 注册表里定义（各自的 `imgsz` 与 `expand`），`/predict` 通过 `?clsModel=v1|v2` 选择；后端把当前激活的模型持久化在 `cls_model` 表（Flyway V6），管理员可在前端「模型管理」页手动切换。默认仍是 v1。
- **Input sizes must match**: 每个分类模型的 `imgsz` / `expand` 与其训练/导出口径绑定（`config.py` 的 `cls_models`：v1=224/无外扩，v2=320/15%），切换分类模型时二者随模型一起切换；检测模型的 `DET_IMGSZ`（默认 640）同样必须与训练/导出一致。不匹配会悄悄掉精度。
- **Color space is asymmetric**: detection preprocesses BGR + letterbox (pad 114), classification preprocesses RGB + center-crop. See `ai-service/app/processing.py` — it was verified against ultralytics 8.4.115 and should not be "simplified" casually.
- **Detection output is already sigmoid'd** and **classification output is already softmax'd** (verified empirically — `decode_detections` must NOT apply sigmoid again, `to_probs` must NOT softmax an already-probability vector). Don't "fix" this by adding a sigmoid/softmax pass.

## Security & hardening gotchas (verified by the test--ver2.0 audit)

These are the things most likely to bite if the system is ever run beyond localhost. Read `test--ver2.0/项目客观评审与优化基准.md` for the full baseline.

- **🔴 Default JWT secret is a live hole.** `app.jwt.secret` defaults to `dev-only-change-this-jwt-secret-32-bytes` in `backend/src/main/resources/application.yml`, and `docker-compose.yml` / `.env.example` also bake it in. The only guard (`ProductionSecurityChecker`) runs solely under `@Profile("prod")`, so any non-prod deployment accepts forged tokens — `test--ver2.0` verified a forged `admin` token returns real data. Before deploying: set `JWT_SECRET` (≥32 bytes) AND run with `SPRING_PROFILES_ACTIVE=prod`. Prefer flipping `ProductionSecurityChecker` to "enforce unless `dev`/`test` profile".
- **`/predict` has no input limits.** `ai-service/app/main.py` does `await file.read()` with no size/type/dimension cap, and `docker-compose.yml` publishes `:8000` to the host. Directly posting a >10 MB file, a GIF/WebP, or a 6000×6000 (36 MP) PNG all succeed. The backend's 10 MB cap is on **compressed bytes only**, so a small-but-huge-dimension PNG ("decompression bomb") passes the backend too. Harden the AI service (Content-Length/Content-Type/pixel caps) or stop publishing port 8000.
- **Dangerous bulk endpoint:** `DELETE /api/admin/species` (no `{id}`) wipes the entire species catalog. Keep the UI confirm, but add server-side protection (e.g. `?confirm=all`) or soft-delete.
- **`recognize()` is not transactional:** the `PROCESSING` record is committed before the AI call; a crash in between leaves it stuck in `PROCESSING` forever. Consider one transaction plus a startup sweep of orphan `PROCESSING` → `FAILED`.
- Default admin `admin` / `admin12345`, MySQL root password, and `JWT_SECRET` in `.env.example` are dev-only — never deploy with them (see Conventions).

## Backend architecture notes

- Package root `com.birdvision`, entry `BirdDetectionApplication` (excludes `UserDetailsServiceAutoConfiguration`; auth is custom JWT, not Spring's UserDetailsService).
- Domain packages mirror the feature split: `auth`, `user`, `recognition` (record + detection result), `species`, `statistics`, `admin` (users/species/records/operation-log), `storage`, `ai` (the `/predict` client), `security` (JWT filter/service), `config` (security, admin bootstrap, prod-safety checker), `common` (uniform `ApiResponse` / error codes / exception handler).
- Schema is managed by **Flyway** (`src/main/resources/db/migration/V1…V5.sql`); Hibernate `ddl-auto` is `validate`. Never hand-edit the DB — add a new `V6__….sql` migration.
- Role model: `USER` / `ADMIN`. `ADMIN_PASSWORD` (env) only seeds the admin on first run. JWT is invalidated immediately on password change / account disable via `credentials_version`.
- `RecognitionService.applyPrediction` writes the record as `PROCESSING`, then `SUCCESS`/`FAILED`; the AI client deliberately does **not** retry (a read-timeout may mean the model already computed, and a retry would double-infer). Failed records can be retried manually via `POST /api/recognitions/{id}/retry`.

## Conventions

- Source comments and all docs are in **Chinese**; keep new doc comments consistent with that unless asked otherwise.
- The project is a graduation-project (毕设) demonstration system — prioritize a working, demonstrable main flow (login → upload → draw boxes → history) over production hardening.
- Default admin is `admin` / `admin12345` (dev only); never commit a real `JWT_SECRET`, `ADMIN_PASSWORD`, or `.env`.
