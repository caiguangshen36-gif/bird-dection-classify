# 鸟类检测与识别平台 —— 测试与优化报告（ver2.0）

- 测试对象：http://localhost:5173（Vue3 前端 :5173 / Spring Boot 后端 :8080 / FastAPI AI 服务 :8000 / MySQL :3306）
- 测试角色：**恶意竞对审计**（以"挑毛病"为目标，专挑 ver1.0 没覆盖的深层问题）
- 测试账号：admin / admin12345
- 测试时间：2026-12-21 17:50 ~ 18:05（Asia/Shanghai）
- 测试方法：源码深度走查（AI/后端/前端三层全量）+ 真实 ONNX 离线推理 + 接口实测 + 安全专项（伪造 Token）
- 上一轮基线：[../test--ver1.0/鸟类检测识别平台测试优化报告.md](../test--ver1.0/鸟类检测识别平台测试优化报告.md)（76 接口用例 + 40 UI 用例）

---

## 0. 结论摘要（先说最狠的）

**主链路（登录→上传→识别→画框→历史）功能正确、AI 推理核心正确**；但本轮挖出了 ver1.0 完全没碰的 **1 个高危安全漏洞 + 3 个中危问题 + 一批低危打磨项**，主要集中在 **AI 服务的输入防护缺失** 与 **后端安全配置的"默认值陷阱"** 上。

| 项目 | 结论 |
|---|---|
| 🔴 高危安全 | **默认 JWT 密钥可伪造 admin Token** —— 用仓库里公开的 `dev-only-change-this-jwt-secret-32-bytes` 伪造 admin token，实测拿到全部用户列表（HTTP 200）。当前运行的后端就用的这个默认密钥。 |
| AI 推理正确性 | 两阶段引擎坐标正确（257 图 249 框，0 越界、0 退化框）；检测输出确为概率（排除"未 sigmoid"疑点）；分类输出确已 softmax（排除"双重 softmax"疑点） |
| AI 输入防护 | `/predict` **无大小/类型/维度三重限制**，14.5MB 大文件、GIF、WebP、6000×6000=36M 像素图全部 200 放行 |
| 解压炸弹 | 后端 10MB 限制只卡"压缩字节数"，116KB 的 36M 像素图实测走后端 200 放行，解码后约 108MB 内存 |
| 已修复确认 | ver1.0 的 BUG-01/02/03/05/08（Multipart 500、删除/重试、筛选、鸟种删除、置信度口径）**均已修复** |

---

## 1. 测试环境与范围

### 1.1 环境

| 组件 | 地址 | 状态 |
|---|---|---|
| 前端（Vite dev） | http://localhost:5173 | 200 |
| 后端（Spring Boot 3 / MySQL / Flyway） | http://localhost:8080/api/health | UP |
| AI 服务（FastAPI / onnxruntime） | http://localhost:8000/health | UP，det+cls 已加载，100 类 |
| MySQL | localhost:3306 | OPEN |

### 1.2 本轮深挖范围（ver1.0 未覆盖）

- **AI 层**：真实加载两个 ONNX 跑离线推理（`ai_batch_test.py`），核对模型输入/输出形状、检测分数是否 sigmoid、分类输出是否 softmax、坐标合法性、耗时分布；直连 :8000 测试大小/类型/维度限制。
- **后端**：事务边界、状态机、文件与 DB 一致性、危险接口、安全配置 profile 缺口。
- **前端**：坐标绘制、竞态、开放重定向、XSS sink。
- **安全专项**：用默认密钥伪造 JWT 验证越权。

### 1.3 测试产物

- 批量推理脚本：[qa-tools/ai_batch_test.py](qa-tools/ai_batch_test.py)（257 张真实鸟图离线推理统计）
- 构造素材：[testdata/](testdata/)（解压炸弹 bomb_6000.png、>10MB big_15mb.png、test.gif、test.webp）
- 关键证据见正文各缺陷的"复现"段落（均为本轮实测定论）。

---

## 2. 缺陷清单

严重度：🔴 高（安全/正确性）｜🟠 中（健壮性/数据一致性/危险操作）｜🟡 低（打磨项）

### 2.1 安全

#### 🔴 SEC-01 默认 JWT 密钥硬编码在仓库，可伪造 admin Token 完全接管系统

- **现象**：用仓库里公开的默认密钥伪造一个 admin JWT，实测调用 `GET /api/admin/users` 返回 **HTTP 200** 和全部用户列表。
- **复现**（本轮已实测）：
  ```text
  密钥：dev-only-change-this-jwt-secret-32-bytes   ← 来自 application.yml / docker-compose.yml / .env.example
  伪造 payload：{ sub: "admin", role: "ADMIN", ver: 1, exp: now+1h }
  用 HS256 签名后：
  GET /api/admin/users?size=1  Authorization: Bearer <伪造token>
  → HTTP 200 { "content": [ { "username": "qatester_393193", ... } ], ... }
  ```
- **原因**：`application.yml` 的 `app.jwt.secret` 默认值是 `dev-only-change-this-jwt-secret-32-bytes`；`docker-compose.yml` 和 `.env.example` 也写死该值。而唯一拦截默认密钥的 `ProductionSecurityChecker` 只在 `@Profile("prod")` 生效（`config/ProductionSecurityChecker.java:8`）。当前运行的后端显然不在 prod profile，于是默认密钥直接可用。
- **影响**：知道该密钥（它在公开仓库里）的任何人，都能伪造任意用户（含 admin）的 Token，进而：读/删所有识别记录、禁用任意用户、**清空整个图鉴**、读操作日志。等于完全失守。
- **修复建议**：
  1. 部署前**必须**通过 `JWT_SECRET` 环境变量替换，并用 `SPRING_PROFILES_ACTIVE=prod` 让 `ProductionSecurityChecker` 兜底。
  2. 更稳妥：把 `ProductionSecurityChecker` 的校验从 `@Profile("prod")` 改为"默认开启，仅 `dev`/`test` profile 豁免"（白名单思维，而非黑名单）。
  3. 同步把 `docker-compose.yml` / `.env.example` 的 `JWT_SECRET` 默认值改成"必填、无默认"（缺省就拒绝启动），消除"忘了改"的可能。

#### 🟡 SEC-02 登录成功后的 `redirect` 参数未校验，存在开放重定向（低危）

- 位置：`frontend/src/views/LoginView.vue:46`
  ```js
  router.push(typeof route.query.redirect === 'string' ? route.query.redirect : '/recognize')
  ```
- 现象：`redirect` 来自 URL query，未校验是否以 `/` 开头。攻击者可诱导用户访问 `/login?redirect=//evil.com`，登录后跳转到外部站（钓鱼）。
- 影响：vue-router 4 对字符串按内部路由解析，`http(s)://` 与 `//` 前缀的绕过效果因版本而异，但这是典型的"信任用户输入做跳转"反模式。
- 建议：`const target = String(route.query.redirect||''); router.push(target.startsWith('/') && !target.startsWith('//') ? target : '/recognize')`。

---

### 2.2 AI 服务（ver1.0 完全未覆盖，本轮主战场）

#### 🟠 AI-01 `/predict` 无「文件大小 / 文件类型 / 图片维度」三重限制，直连 :8000 可被 DoS / 传任意文件

- **现象**（本轮实测，均直连 :8000，不经后端）：
  | 输入 | 结果 |
  |---|---|
  | 14.5MB PNG（超后端 10MB 限制） | **HTTP 200**，正常推理 |
  | GIF（`test.gif`） | **HTTP 200**，正常推理 |
  | WebP（`test.webp`） | **HTTP 200**，正常推理 |
  | 6000×6000=36M 像素 PNG（116KB） | **HTTP 200**，2.36s 处理完 |
- **原因**：`ai-service/app/main.py:86` 只有 `content = await file.read()`，无任何 `Content-Length`、`Content-Type`、像素上限校验；`Image.open` 靠 PIL 自动嗅探格式（GIF/WebP/BMP/TIFF 全能开），与后端"仅 JPG/PNG"白名单完全脱节。而 `docker-compose.yml:29` 把 AI 服务 `8000` 端口直接映射到宿主机，等于把这个无防护的推理服务暴露给网络。
- **影响**：绕过后端直接打 AI 服务，可传任意大文件/任意格式；CPU 推理是重负载（每请求约 0.4~2s CPU），无鉴权 + 无限流 = 稳定的 CPU 耗尽 DoS 面。
- **修复建议**：在 FastAPI 层加 `Content-Length` 上限（如 10MB，与后端一致）、限制 `Content-Type` 为 `image/jpeg|image/png`、限制解码后像素上限（如 `PIL.Image.MAX_IMAGE_PIXELS` 设为 2000 万）；若 AI 服务只应被后端内网调用，`docker-compose` 里 `ai` 服务去掉 `ports` 映射，仅后端容器可达。

#### 🟠 AI-02 「10MB 限制」只卡压缩字节，不卡解码维度 → 解压炸弹可打穿后端

- **现象**（本轮实测）：`bomb_6000.png`（116KB，6000×6000=36M 像素）通过后端 `POST /api/recognitions` 上传 → **HTTP 200 SUCCESS**，后端 `ImageIO.read` 与 AI 的 PIL 都完整解码成约 108MB RGB 数组后才缩到 640。
- **原因**：后端 `application.yml:20` 的 `max-file-size: 10MB` 限制的是**压缩后的字节数**，`StorageService.validatedExtension`（`storage/StorageService.java:120`）用 `ImageIO.read` 做校验但 `ImageIO` 无像素上限防护；AI 侧 PIL 默认 `MAX_IMAGE_PIXELS≈8900 万` 之前只告警不报错。
- **影响**：一张几十 KB 的 PNG 即可让后端+AI 各吃 100MB+ 内存；并发几张即可 OOM。10MB 限制形同虚设（对大维度、高压缩比的图片）。
- **修复建议**：后端在 magic/ImageIO 校验前，先读图片头部尺寸（`ImageIO.getImageReaders` 取 width/height）并拒绝超过阈值（如 8000×8000）；AI 侧显式设 `Image.MAX_IMAGE_PIXELS = 20_000_000` 并在超限时返回 400。

#### 🟡 AI-03 `clip_boxes` 边界 off-by-one：框的右/下边被裁到 `width/height` 而非 `width-1/height-1`

- 位置：`ai-service/app/processing.py:116-123`
  ```python
  out[:, 2] = np.clip(out[:, 2], 0, width)   # 应为 width-1
  ```
- 现象（实测）：257 图 249 框中 **28 个框 x2 == 3840.0**（恰为图片宽度）。有效像素坐标是 `0..3839`，x2=3840 会超出 1 像素；numpy 切片 `rgb[y1:y2]` 因右开区间不出错，但前端 `strokeRect` 会在最右/下边缘画越界 1px。
- 影响：画框在贴边鸟上右/下边框被裁掉/溢出，视觉小瑕疵；坐标语义不严谨。
- 建议：`clip` 上限改为 `width - 1`、`height - 1`（并对 `x1<x2`、`y1<y2` 做最终钳制）。

#### 🟡 AI-04 分类无置信度下限、检测框无数量上限

- 现象：`engine.py:86` 只按 `conf_thresh=0.25` 过滤检测框，对 `cls_conf` 无任何下限；一张图 50 只鸟就串行做 50 次分类推理，耗时长、且会吐出一堆 `conf≈0.001` 的低可信框（ver1.0 BUG-08 的根因仍在模型层）。
- 建议：加 `CLS_CONF_THRESH`（如 0.05）过滤；加 `MAX_DETECTIONS`（如 20）上限；对多个框做 batch 分类（onnxruntime 支持 batch 输入）。

#### 🟡 AI-05 `to_probs` 靠"sum≈1 且非负"启发式区分 softmax/logits，脆弱

- 位置：`ai-service/app/processing.py:54-64`。当前分类模型导出已带 softmax（实测 sum=1.0、min=0.0003），侥幸正确；但若换模型导出为 logits 且恰逢"全正且和≈1"（极端罕见）会误判不做 softmax。检测侧同理——本轮实测确认检测输出已是概率（min=0、max≈0.95），`decode_detections` 注释"已 sigmoid"成立，**无双重 sigmoid bug**。
- 建议：导出模型时显式固定"ONNX 图是否含 softmax/sigmoid"，并在 `class_names.json` 旁附带一个 `model_meta.json` 声明该口径，别靠数值启发式猜。

#### ✅ AI-06 已排除的疑点（实测结论，供记录）

- 检测输出不是原始 logits，**已含 sigmoid**（`decode_detections` 正确，未拿 logits 当概率）。
- 分类输出**已含 softmax**（`to_probs` 直接放行，未双重 softmax）。
- 引擎坐标正确：257 图 0 越界框、0 退化框；单图推理 p50=405ms、p90=506ms、max=697ms（当前数据集性能无虞）。

---

### 2.3 后端（事务 / 状态机 / 数据一致性）

#### 🟠 B-01 `recognize()` 非整体事务：PROCESSING 记录先落库再调 AI，崩溃即永久卡死

- 位置：`recognition/RecognitionService.java:59-71`。`recognize` 无 `@Transactional`，流程是 `storeImage` → `save(PROCESSING 记录)`（各自独立提交）→ `applyPrediction`（再开新事务存 detections、改状态）。
- 现象：若进程在 `save(record)` 之后、`applyPrediction` 之前崩溃/被杀，这条记录永远停在 `PROCESSING`（前端"处理中"），无任何后台补偿机制把它置为 FAILED；且 `detections` 与 record 状态分两次事务提交，存在"detections 已写入但状态仍是 PROCESSING"的短暂窗口。
- 建议：外层包一个事务，让"建 PROCESSING 记录"与后续状态流转原子化；或加一个启动时把孤儿 `PROCESSING` 置为 `FAILED` 的兜底（`@Scheduled` 或 `ApplicationRunner`）。

#### 🟡 B-02 `Status.PENDING` 是死状态，前后端/统计都在暴露"待处理"

- 位置：`recognition/RecognitionRecord.java:24` 定义 `PENDING`；`StatisticsService.java:69` 统计 `pending`；前端筛选下拉（`RecordsView.vue:11`、`admin/RecordsView.vue:13`）与 `format.js` 都有"待处理"。
- 现象：全代码库**没有任何地方** `setStatus(PENDING)`（`recognize` 直接置 `PROCESSING`），所以 PENDING 计数恒为 0、筛选"待处理"永远空结果，误导用户/管理员。
- 建议：要么删除 PENDING 状态，要么在入库前先置 PENDING 再转 PROCESSING（补全状态机语义），并统一前后端文案。

#### 🟠 B-03 `DELETE /api/admin/species`（无 id）= 一键清空整个图鉴，危险批量接口

- 位置：`admin/AdminSpeciesController.java:131-141` + `SpeciesService.clearAll()`。
- 现象：一个不带路径参数的 `DELETE /api/admin/species` 就删除全部鸟种并清空示例图。前端有 confirm 二次确认，但接口层面一击即毁；误拼 URL、脚本 bug、或拿到 admin token 的攻击者（见 SEC-01）都可瞬间清库。
- 建议：把清空能力移到独立路径（如 `DELETE /api/admin/species` 保持，但要求显式 `?confirm=all` 或改成 `POST /api/admin/species/clear`），并考虑软删除/备份。

#### 🟡 B-04 文件删除与 DB 事务分离，易产生孤儿文件

- 位置：`RecognitionService.deleteByAdmin/delete`（`recognition/RecognitionService.java:134-148,204-213`）在事务内删 DB 记录、事务外删文件；`SpeciesService.clearAll/delete`（`species/SpeciesService.java:91-114`）在事务内删文件、DB 回滚会与已删文件不一致；`SpeciesService.uploadImage`（`:116-126`）非事务、先存新图再删旧图。
- 影响：任一步文件删除抛异常（磁盘满、权限、文件被占用），都会留下 DB 与磁盘不一致的孤儿文件，长期占用 `uploads/`。
- 建议：统一"先改 DB、后删文件（best-effort + 日志）"，或引入定时清理孤儿文件的任务。

#### 🟡 B-05 `ProductionSecurityChecker` 用黑名单 profile 兜底，漏设即裸奔

- 位置：`config/ProductionSecurityChecker.java:8` `@Profile("prod")`。与 SEC-01 同源：默认 profile 下不校验默认密钥。建议改为"非 dev/test 一律校验"。

#### 🟡 B-06 登录限流器为内存 Map，无过期清理、无剩余时间提示

- 位置：`auth/LoginAttemptLimiter.java`。`ConcurrentHashMap` 只增不减（仅在访问/成功时移除），攻击者可构造海量用户名各失败 4 次，撑大内存；429 响应也不带剩余等待时长。ver1.0 已提（BUG-10），本轮补充"无过期清理"这一细节。

---

### 2.4 前端

#### 🟡 F-01 登录 `redirect` 开放重定向（见 SEC-02，同源）

#### 🟡 F-02 检测框标签在图片右边缘溢出画布被裁剪

- 位置：`utils/drawBoxes.js:38-40`。标签宽 `textWidth + padding*2`，当鸟框靠近右边缘时 `x + 标签宽 > width`，标签文字被画布裁掉。建议：`x + labelWidth > width` 时把标签画在框内侧。

#### 🟡 F-03 状态筛选/统计暴露死状态 PENDING（见 B-02）

---

## 3. 与 ver1.0 的对比（已修复确认）

| ver1.0 编号 | 问题 | ver2.0 结论 |
|---|---|---|
| BUG-01 | 非 multipart 上传返回 500 | ✅ 已修（`GlobalExceptionHandler` 已加 `MultipartException` → 400） |
| BUG-02 | 无删除/重试 | ✅ 已加（记录详情页有"删除/重新识别"按钮，接口闭环） |
| BUG-03 | 用户记录无筛选 | ✅ 已加（状态/鸟种/时间筛选栏） |
| BUG-05 | 鸟种无删除 | ✅ 已加（`DELETE /api/admin/species/{id}` + `clearAll`） |
| BUG-08 | 置信度口径偏"低"且无说明 | ✅ 已拆分（AI 返回 `detConf`/`clsConf`，前端分别展示"检测/分类置信度"） |
| BUG-04 | 管理端记录详情跳用户视图 | ✅ 已加独立 admin 详情页（`admin/RecordDetailView.vue`，展示 username） |
| BUG-10/11 | 限流内存版 / JWT 存 localStorage | ⚠️ 仍存在（见 B-06 / SEC-02 相关） |

> 说明：ver1.0 的"线上代码与仓库不一致"（BUG-13）本轮已不存在——当前 `frontend/src` 已是完整实现（图鉴/统计/后台管理均已就位）。

---

## 4. 实测数据附录

### 4.1 AI 批量离线推理（257 张真实鸟图，`ai_batch_test.py`）

```
图片总数: 257
检测到鸟的图: 220  (85.6%)
总检测框数: 249
多鸟图(>1 框): 24
越界框(x1<0 或 x2>width 等): 0
退化框(宽高<=0): 0
贴边框(x2==width 或 y2==height): 28     ← AI-03 off-by-one
单图推理耗时(ms): min=124 p50=405 p90=506 max=697
```

### 4.2 接口对比实测（AI 直连 :8000 vs 后端 :8080）

| 输入 | AI :8000 直连 | 后端 :8080 |
|---|---|---|
| 14.5MB PNG | **200 放行** | 413 拒绝 |
| GIF | **200 放行** | 400 拒绝 |
| WebP | **200 放行** | 400 拒绝 |
| 116KB / 36M 像素 PNG | **200 放行** | **200 放行**（解压炸弹） |
| retry SUCCESS 记录 | — | 400（正确） |

### 4.3 安全实测

- 用默认密钥 `dev-only-change-this-jwt-secret-32-bytes` 伪造 admin JWT → `GET /api/admin/users` **HTTP 200**（拿到用户列表）。→ SEC-01。

---

## 5. 优化建议汇总（按优先级）

| 优先级 | 编号 | 建议 | 工作量 |
|---|---|---|---|
| **P0** | SEC-01/B-05 | 替换 JWT 密钥 + 强制 prod profile + 校验改为白名单豁免 | 1 小时 |
| P1 | AI-01/AI-02 | AI 服务加大小/类型/维度三重限制；内网化 8000 端口 | 半天 |
| P1 | B-01 | `recognize` 事务化 + 孤儿 PROCESSING 兜底 | 半天 |
| P2 | B-03 | 清空图鉴接口加确认参数/独立路径 | 半小时 |
| P2 | AI-04 | 加 cls_conf 阈值 + 检测框上限 + batch 分类 | 1 天 |
| P3 | AI-03 | clip off-by-one 修正 | 10 分钟 |
| P3 | B-02/F-03 | 清理死状态 PENDING | 半小时 |
| P3 | B-04 | 文件删除统一 best-effort + 孤儿清理 | 半天 |
| P3 | AI-05 | 模型口径显式声明（model_meta.json） | 半小时 |
| P3 | SEC-02/F-01 | redirect 参数校验 | 10 分钟 |
| P3 | F-02 | 检测框标签右边缘内收 | 10 分钟 |
| P3 | B-06 | 限流器加过期清理 + 剩余时间提示 | 半天 |

---

## 6. 测试遗留数据说明

1. **构造素材**：`testdata/` 下的 `bomb_6000.png`、`big_15mb.png`、`test.gif`、`test.webp` 仅作测试用，可保留或删除。
2. **测试识别记录**：本轮通过后端上传的 bomb 记录 id=46 已删除；未遗留新记录。
3. **伪造 Token**：临时文件已清理，未落盘。
4. **admin 密码**未改动，仍为 admin12345（**演示前务必改**）。

---

*报告由源码走查 + 真实 ONNX 推理 + 接口实测 + 安全专项共同生成；所有 🔴🟠 结论均有实测证据支撑。*
