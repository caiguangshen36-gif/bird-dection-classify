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
- `ai-service/README.md`, `backend/README.md` — layer-specific run instructions and API details.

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
- Model files (`bird_det.onnx`, `bird_cls_top100.onnx`, `class_names.json`) are **not committed**; `ai-service/models/` only has `.gitkeep` + `class_names.example.json`. `/health` returns UP even when models are missing, but `/predict` returns 503 naming the missing file.
- **Input sizes must match**: the `DET_IMGSZ` / `CLS_IMGSZ` env vars (default 640 / 224) must equal the `imgsz` used at training/ONNX export. Mismatch silently degrades inference.
- **Color space is asymmetric**: detection preprocesses BGR + letterbox (pad 114), classification preprocesses RGB + center-crop. See `ai-service/app/processing.py` — it was verified against ultralytics 8.4.115 and should not be "simplified" casually.

## Backend architecture notes

- Package root `com.birdvision`, entry `BirdDetectionApplication` (excludes `UserDetailsServiceAutoConfiguration`; auth is custom JWT, not Spring's UserDetailsService).
- Domain packages mirror the feature split: `auth`, `user`, `recognition` (record + detection result), `species`, `statistics`, `admin` (users/species/records/operation-log), `storage`, `ai` (the `/predict` client), `security` (JWT filter/service), `config` (security, admin bootstrap, prod-safety checker), `common` (uniform `ApiResponse` / error codes / exception handler).
- Schema is managed by **Flyway** (`src/main/resources/db/migration/V1…V4.sql`); Hibernate `ddl-auto` is `validate`. Never hand-edit the DB — add a new `V5__….sql` migration.
- Role model: `USER` / `ADMIN`. `ADMIN_PASSWORD` (env) only seeds the admin on first run. JWT is invalidated immediately on password change / account disable via `credentials_version`.
- `RecognitionService.applyPrediction` writes the record as `PROCESSING`, then `SUCCESS`/`FAILED`; the AI client deliberately does **not** retry (a read-timeout may mean the model already computed, and a retry would double-infer). Failed records can be retried manually via `POST /api/recognitions/{id}/retry`.

## Conventions

- Source comments and all docs are in **Chinese**; keep new doc comments consistent with that unless asked otherwise.
- The project is a graduation-project (毕设) demonstration system — prioritize a working, demonstrable main flow (login → upload → draw boxes → history) over production hardening.
- Default admin is `admin` / `admin12345` (dev only); never commit a real `JWT_SECRET`, `ADMIN_PASSWORD`, or `.env`.
