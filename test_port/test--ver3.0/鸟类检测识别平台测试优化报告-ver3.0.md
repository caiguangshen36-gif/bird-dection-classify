# 鸟类检测与识别平台 —— 全面测试与优化报告（ver3.0）

- 测试对象：http://localhost:5173（Vue3 前端 :5173 / Spring Boot 后端 :8080 / FastAPI AI 服务 :8000 / MySQL）
- 测试角色：**恶意审计测试员**（挑毛病；对照 ver1.0 / ver2.0 复核，并覆盖 v2 模型切换新面）
- 测试账号：admin / admin12345（管理员）；另注册普通用户 `v3user_762152`
- 测试时间：2026-12-22 11:14 ~ 11:30（Asia/Shanghai）
- 测试方法：源码走查（库表 / 后端 / 前端 / AI）+ 浏览器实点 + 接口实测 + 安全专项
- 上一轮基线：
  - [../test--ver1.0/鸟类检测识别平台测试优化报告.md](../test--ver1.0/鸟类检测识别平台测试优化报告.md)
  - [../test--ver2.0/鸟类检测识别平台测试优化报告-ver2.0.md](../test--ver2.0/鸟类检测识别平台测试优化报告-ver2.0.md)

---

## 0. 结论摘要

**主链路（登录 → 上传 → 识别 → 画框 → 历史）仍然可用。** 后台「模型管理」能切换 v1/v2，切换后新识别的 `modelVersion` 会跟着变。ver1.0 已修的一批功能缺口（删除/重试、筛选、管理端详情、鸟种删除、置信度拆分）本轮复核仍在。

本轮仍挖出 **1 个高危安全漏洞（默认 JWT 密钥可伪造 admin，实测 `GET /api/admin/users` 返回 200）**，以及 ver2.0 已报、至今未修的 AI 输入无上限、解压炸弹、PROCESSING 孤儿、一键清空图鉴。相对 ver2.0 的**新面**是分类模型 v2 与 `cls_model` 表：切换本身能跑通，但缺少「仅允许一个激活模型」的库约束、切换前不检查模型是否已加载、库里的 `imgsz`/`expand_ratio` 不参与推理。识别默认仍是 **v1**；同一张赤颈鸭实拍，v1 把主框标成「噪鹃 54.4%」，v2 两个框都判「赤颈鸭」。

| 项目 | 结果 |
|---|---|
| 环境 | 前端 200；后端 `/api/health` UP；AI `/health` UP，det + cls v1/v2 均已加载，100 类 |
| 主链路 | 记录列表/详情画框正常；4K 图推理约 2.0~2.3 s |
| 模型切换 | 管理员可切 v1↔v2；普通用户 403；未知 key 400；切到 v2 后识别返回 `self-trained-v2`；测完已恢复 v1 |
| 安全 | 默认密钥伪造 admin Token 仍成功；普通用户读他人记录 400；未登录后台 401 |
| 上传 | 后端伪造图 / 伪装 GIF / >10MB 仍拒绝；6000×6000 PNG（116KB）后端仍 200；AI 直连仍接受 GIF / WebP / 14.5MB |
| 图鉴 | 100 种与模型一致；示例图全部为「无」；简介多为英文标签句，分布为空 |

**最需要先处理的三件事**：换掉默认 JWT 密钥并让校验默认生效；给 AI `/predict` 加大小/类型/像素上限并考虑内网化 8000；模型管理默认切到 v2，且禁止激活未加载模型。

---

## 1. 测试概览

### 1.1 环境

| 组件 | 地址 | 状态 |
|---|---|---|
| 前端（Vite dev） | http://localhost:5173 | 200 |
| 后端 | http://localhost:8080/api/health | UP |
| AI 服务 | http://localhost:8000/health | UP，`clsModels.v1=true`，`clsModels.v2=true`，`classCount=100` |
| 当前激活分类模型 | `GET /api/admin/models` | 测试开始与结束均为 `v1` |

### 1.2 相对前两轮的新范围

ver2.0 之后仓库新增提交 `7e1bffe`（分类模型 v2 + 后台切换）：

- Flyway `V6__cls_model.sql`，表 `cls_model`
- `GET /api/admin/models`、`POST /api/admin/models/{key}/activate`
- 前端 `/admin/models`（`ModelsView.vue`）
- AI `/predict?clsModel=`、`GET /models`，v2 使用 imgsz=320、crop 外扩 15%

本轮把数据库设计、后端接口、前端组件作为主维度，AI 服务作为识别链路的必要一层一并测。

### 1.3 功能清单（本轮纳入）

登录/注册、识别上传与画框、记录筛选/详情/删除、图鉴搜索与详情、个人/全局统计、账号改密、用户管理（含搜索）、全部记录、图鉴管理（含清空按钮，未执行清空）、模型管理切换、操作日志、路由守卫、404、普通用户越权、移动端 390 宽、PENDING 死状态筛选、角色本地篡改。

### 1.4 测试产物

- 接口结果：[qa-tools/api-audit-results.json](qa-tools/api-audit-results.json)
- 脚本：[qa-tools/api-audit.ps1](qa-tools/api-audit.ps1)
- 截图：`qa-tools/shots/`（索引见附录 A）
- 实拍样张：`testdata/bird_sample.jpg`

---

## 2. 缺陷清单

严重度：🔴 高（安全/正确性）｜🟠 中（功能缺口/一致性/危险操作）｜🟡 低（打磨项）

### 2.1 安全

#### 🔴 SEC-01 默认 JWT 密钥仍可伪造 admin Token

- **现象（本轮实测）**：使用仓库默认密钥构造 admin Token 后，请求 `GET /api/admin/users?size=1` 返回 **HTTP 200**。当前运行中的后端仍接受该默认密钥。
- **原因**：`backend/src/main/resources/application.yml` 中 `app.jwt.secret` 默认值仍是 `dev-only-change-this-jwt-secret-32-bytes`；`docker-compose.yml` / `.env.example` 同样带此默认值。`ProductionSecurityChecker` 仅在 `@Profile("prod")` 生效，本地与默认启动不会拦截。
- **影响**：持有默认密钥即可冒充管理员，读取用户列表、删记录、切模型、清空图鉴。ver2.0 已报，本轮确认仍在。
- **修复建议**：
  1. 部署必须设置足够长的 `JWT_SECRET`，并启用 `prod` profile。
  2. 把校验改成「默认开启，仅 `dev`/`test` 豁免」。
  3. Compose / `.env.example` 去掉密钥默认值，缺省则拒绝启动。

#### 🟠 SEC-02 默认口令与端口暴露仍写在模板里

- `.env.example` 仍含 `admin` / `admin12345`、MySQL root 密码、默认 `JWT_SECRET`。
- Compose 仍把 MySQL `3306`、AI `8000`、后端 `8080` 映射到宿主机。AI 服务无鉴权，直连即可推理（见 AI-01）。
- **建议**：模板改为必填；AI 端口仅后端容器可达。

#### 🟡 SEC-03 登录 `redirect` 仍未校验（本轮未跳出站点）

- 位置：`frontend/src/views/LoginView.vue` 登录成功后 `router.push(route.query.redirect)`。
- **本轮实测**：`/login?redirect=https://example.com` 登录后落到 `/https://example.com` 的 404；`redirect=//example.com` 落到 `//example.com` 的 404。当前 Vue Router 没有把这两种值送出本站，但代码仍把任意字符串当内部路由。
- **建议**：只接受以 `/` 开头且不以 `//` 开头的站内路径。

#### 🟡 SEC-04 JWT 与角色放在 localStorage，前端路由可被本地改角色骗过

- Token 存在 `bird-token`，用户信息存在 `bird-user`。`isAdmin` 只看 `localStorage` 里的 `role`。`main.js` 启动时不调用 `/auth/me`。
- **本轮实测**：普通用户 `v3user_762152` 直接访问 `/admin/users` 会被重定向到 `/recognize`。把 `bird-user.role` 改成 `ADMIN` 并刷新后，侧边栏出现管理菜单，能打开 `/admin/models`；接口返回「没有权限执行此操作」。属于 UI 越权展示，真正的写操作仍被后端 403 挡住。
- **建议**：启动时 `fetchMe()`；管理路由以服务端角色为准。中长期可改为 HttpOnly Cookie。

#### 🟡 SEC-05 登录限流仍是内存 Map，且可被用来锁死指定用户名

- `LoginAttemptLimiter` 按用户名计数，5 次失败锁 15 分钟；重启即清零；429 不返回剩余时间。攻击者对 `admin` 连续失败即可让管理员暂时无法登录。用户名无长度上限。
- **建议**：按 IP+用户名；持久化或 Redis；429 带剩余分钟；限制用户名长度。

### 2.2 数据库设计

#### 🟠 DB-01 `cls_model.active` 没有「全局仅一行激活」约束

- `V6__cls_model.sql` 只有 `model_key` UNIQUE，`active` 为普通 BOOLEAN。
- `ClsModelService.activate()` 在事务里循环改标记，没有 `SELECT … FOR UPDATE`，也没有 `UPDATE cls_model SET active = (model_key = ?)`。
- `activeKey()` 使用 `findByActiveTrue()`。若并发切换写出两行 `active=true`，Spring Data 会因结果不唯一抛错，后续识别可能整体失败。若零行激活，则静默回落到 `v1`，与页面展示可能不一致。
- **建议**：用单条 UPDATE 切换；增加「只能有一个 active」的约束（生成列 / 部分唯一索引，或改成单行配置表）。

#### 🟠 DB-02 识别记录没有 `cls_model_key`，历史只能靠 AI 返回的版本字符串

- `recognition_record.model_version` 存的是 `self-trained-v1` / `self-trained-v2`，没有外键指向 `cls_model`。
- 失败重试会读取**当前**激活模型，并覆盖原来的 `model_version`。一次 v1 失败、管理员切到 v2 后再重试，记录会变成 v2 结果。
- **建议**：落库时同时写入 `cls_model_key`；重试默认沿用原模型，除非用户明确要求换模型。

#### 🟠 DB-03 库中的 `imgsz` / `expand_ratio` 不参与推理，存在展示漂移

- 管理页展示的输入尺寸、外扩比例来自 MySQL。
- 真正推理只把 `model_key` 传给 AI；AI 使用 `ai-service/app/config.py` 的注册表。环境变量 `CLS_IMGSZ_V2` / `CLS_EXPAND_V2` 改了运行口径，页面仍显示 Flyway 种子值。
- 后端 `AiInferenceClient.ClsModelRuntime` 只取了 `key` 和 `loaded`，丢掉了 AI `/models` 已返回的实时 `imgsz`/`expand`。
- **建议**：页面展示以 AI 实时元数据为准，或启动时校验 DB 与 AI 配置一致。

#### 🟡 DB-04 `species.chinese_name` 不唯一；`detection_result.class_id` 无外键

- 创建/更新只检查 `class_id` 是否重复。两个图鉴条目可以同名，统计按 `species_name` 字符串聚合时会合并。
- 检测结果保存 `class_id` + 名称快照，删除或改名图鉴不会改历史。这对「历史不被目录编辑改写」是合理的，但清空图鉴后历史 `class_id` 会悬空。一致性检查目前 100/100 匹配。
- **建议**：中文名加唯一约束（或明确允许重名并改统计口径）；`class_id` 是否做 FK 需先定「删目录是否保留历史」策略。

#### 🟡 DB-05 用户无法删除；状态/角色是自由 VARCHAR；识别记录无 `updated_at`

- `recognition_record.user_id`、`operation_log.operator_id` 指向 `sys_user` 且无 `ON DELETE`。系统没有删用户接口，测试账号只能禁用。手工 `DELETE FROM sys_user` 会因外键失败。
- `status`、`role` 无 CHECK。`PENDING` 仍是实体默认值，但写入路径直接落 `PROCESSING`。
- 卡在 `PROCESSING` 的记录没有「最后状态变更时间」，排查困难。
- **建议**：补状态检查约束；给记录加 `updated_at`；若需要清理测试账号，提供级联删除或明确「只禁用」。

#### 🟡 DB-06 测试环境不跑 Flyway，V6 约束在单测里验证不到

- `application-test.yml` 使用 H2 `create-drop` 且关闭 Flyway。`ClsModelServiceTest` 只覆盖单线程切换成功路径。
- **建议**：至少加一条 Testcontainers/MySQL 迁移测试，覆盖种子数据与激活唯一性。

### 2.3 后端接口

#### 🟠 B-01 `recognize()` 仍非整单事务，PROCESSING 可能永久卡住

- `RecognitionService.recognize()` 无 `@Transactional`：先存图、再 `save(PROCESSING)` 并提交，然后才调 AI。进程在这之间退出，记录会一直停在「处理中」。
- 重试只允许 `FAILED`，卡住的 `PROCESSING` 无法重试。启动时没有把孤儿 `PROCESSING` 扫成 `FAILED`。
- 删除不检查状态：推理尚未结束时若记录被删，随后 `applyPrediction` 仍可能把实体写回。
- **建议**：能合并的步骤放进事务；启动或定时把超时 `PROCESSING` 标为 `FAILED`；删除与回写互相排斥。

#### 🟠 B-02 `DELETE /api/admin/species`（无 id）仍可一键清空图鉴

- 接口无 `confirm` 参数。前端有 `window.confirm`，挡不住直接调 API。操作日志里已有 2026-12-21 的 `CLEAR_SPECIES`「清空图鉴 100 个鸟种」，说明该接口在真实环境被用过。
- 本轮未再次执行清空。普通用户调用返回 403，未登录返回 401。
- **建议**：改为独立路径或强制 `?confirm=all`；考虑软删除。

#### 🟠 B-03 模型切换不检查 AI 是否已加载该模型

- `ClsModelService.activate()` 只确认 key 存在于 `cls_model` 表。`overview()` 虽向 AI 询问 `loaded`，切换时不用这个结果。
- 若 v2 的 onnx 缺失，管理员仍能把全局模型切到 v2，之后所有新识别失败。AI 宕机时 `loaded` 显示「未知」，切换同样放行。
- **建议**：目标模型未加载则拒绝切换；页面在 `loaded !== true` 时禁用按钮并说明原因。

#### 🟠 B-04 后端 10MB 限制仍挡不住解压炸弹

- **本轮实测**：`bomb_6000.png`（116231 字节，6000×6000）经 `POST /api/recognitions` 返回 **200**，记录 id=65（测后已删）。
- `StorageService.validatedExtension` 会 `ImageIO.read` 整图，但不先读宽高。小文件高像素图会在后端和 AI 两侧完整解码。
- **建议**：解码前读取尺寸，超过阈值（例如 2000 万像素）直接 400。

#### 🟡 B-05 文件与数据库删除顺序仍不统一

- 识别记录：先提交删库，再删文件；文件删除失败会 500，库已无记录。
- 图鉴 `clearAll`：先删文件再 `deleteAll`，事务回滚会造成「库还在、图没了」。
- **建议**：统一「先改库、后尽力删文件并打日志」，另加孤儿文件清理。

#### 🟡 B-06 识别失败时前端只看到笼统错误，FAILED 记录入口弱

- AI 的 503「缺少模型文件」会被客户端收成「AI 推理服务暂时不可用」。`applyPrediction` 失败后记录已是 FAILED，但识别页只显示错误文案，不链到该记录。
- 管理端详情页不能重试他人失败记录。
- **建议**：把 AI 的明确错误透出；失败时给出记录链接；管理员可代为重试。

#### 🟡 B-07 操作日志不完整，模型切换的 `target_id` 为空

- 已记录：用户启停、图鉴维护、管理员删记录、模型切换。
- 未记录：登录、注册、改密、用户自己识别/删记录。
- 本轮日志可见 `SWITCH_CLS_MODEL`，对象列为 `CLS_MODEL`，没有 `#id`。
- 日志列表无筛选。
- **建议**：切换日志写入模型 id；补关键认证事件；列表支持按操作类型筛选。

#### 🟡 B-08 其它接口问题

- 禁用用户不会提升 `credentials_version`；重新启用后，未过期的旧 Token 会再次可用（禁用期间过滤器会因 `enabled=false` 拒绝）。
- 识别接口无按用户限流，单次可读 AI 60 秒。
- `backend/README.md` 未记载 `/api/admin/models`。
- 用户管理页对当前管理员仍显示「禁用」，点下去才报「不能禁用当前登录账号」。

### 2.4 模型切换与识别效果（ver2.0 之后的新面）

#### 🟠 MOD-01 系统默认仍激活精度更低的 v1

- 文档 `模型优化训练策略.md` 写明 held-out top-1：v1 64.40%，v2 72.48%。V6 种子把 `v1.active=TRUE`。管理页可以切到 v2，但新环境默认仍走 v1。
- 识别页不展示「当前将使用哪个分类模型」，只在结果里事后显示 `modelVersion`。
- **建议**：默认激活 v2；识别页展示当前模型；管理页展示 held-out 指标。

#### 🟠 MOD-02 实拍对比：同一张赤颈鸭，v1 主框误判为噪鹃，且一只鸟出了两个重叠框

- 样张：`testdata/bird_sample.jpg`（雄性赤颈鸭，栗头、淡黄顶、灰身）。
- **v1（当前默认，记录 #66）**：
  - 框 1：噪鹃，检测 89.2%，分类 54.4%，坐标约 `(9,1374)→(2469,2144)`
  - 框 2：赤颈鸭，检测 29.5%，分类 100%，坐标约 `(1652,1374)→(2484,2129)`
- **v2（AI 直连 `clsModel=v2`）**：两个框均为赤颈鸭，分类置信度约 100% / 99.8%。
- 页面截图见 `qa-tools/shots/ver3-record-66b.png`：两框高度重叠，对应同一只鸟。NMS IoU 阈值 0.45 没有压掉这对框。统计按框计数，这张图会给「噪鹃」「赤颈鸭」各加 1。
- **建议**：默认 v2；收紧 NMS 或增加同类框合并；低检测置信度框在结果表中降级显示。

#### 🟡 MOD-03 模型管理页缺少准确率、检测模型状态和刷新

- 表格有版本、尺寸、外扩、加载状态，没有 top-1。
- 不展示检测模型是否加载（AI `/models` 已返回 `detection.loaded`）。
- `loaded` 为「未知」时没有手动刷新。
- 切换确认文案不区分「未加载」。
- 页面局部样式使用了 `--border`，全局样式表定义的是 `--line`。

#### 🟡 MOD-04 `/health` 与 `/model-info` 的 `modelVersion` 不随当前分类模型变化

- 本轮 AI `/health` 始终返回 `self-trained-v1`，即使后台已切到 v2。真正随请求变化的是 `/predict` 响应里的 `modelVersion`。
- 图鉴一致性检查展示的也是 `/model-info` 的 `self-trained-v1`。
- **建议**：健康检查改为报告当前默认/已加载集合，避免演示时口径混乱。

### 2.5 AI 服务

#### 🟠 AI-01 `/predict` 仍无大小 / 类型 / 维度限制，且无鉴权

- **本轮直连 :8000 实测**：GIF 200、WebP 200、14.5MB PNG 200。
- `main.py` 仍是 `content = await file.read()`，PIL 能打开的格式都收。
- **建议**：与后端对齐 10MB + JPG/PNG + 像素上限；无鉴权则不要把 8000 暴露到宿主机。

#### 🟡 AI-02 `clip_boxes` 仍把右/下边裁到 `width`/`height`

- 记录 #62 详情表中 x2=**3840**，原图宽度即为 3840。截图 `ver3-record-detail.png` 中框贴右边缘。
- **建议**：上限改为 `width-1` / `height-1`。

#### 🟡 AI-03 无分类置信度下限、无最大框数、逐框串行分类

- 只按检测阈值 0.25 过滤。分类取 argmax，即使分类置信度接近均匀分布也会给出种名。
- 框很多时耗时线性增加。过小 crop 会被静默丢弃，调用方看到的框数少于检测数。
- **建议**：`CLS_CONF_THRESH`、`MAX_DETECTIONS`、batch 分类。

#### 🟡 AI-04 `/predict` 在事件循环里同步跑 CPU 推理

- `async def predict` 在 `await file.read()` 之后直接调用 `engine.predict()`，单 worker 下会堵住 `/health`。
- **建议**：把推理放到线程池；需要时再加 worker，并注意内存。

#### 🟡 AI-05 文档未跟上双模型

- `ai-service/README.md` 仍只写 `/predict` `/health` `/model-info`，未写 `/models` 与 `CLS_MODEL_V1/V2`。
- 根 `README.md` 仍写健康检查字段 `clsModelLoaded`，实际已是 `clsModels` 映射。
- `模型优化训练策略.md` 仍有「v2 未切换推理」的旧句子，与当前代码不符。

#### ✅ AI-06 本轮确认仍成立的正确性

- 切换 `clsModel` 时，`imgsz` 与 `expand` 随 v1/v2 一起切换。
- 返回给前端的 bbox 仍是原始检测框，v2 外扩只影响分类 crop。
- 未知 `clsModel=v9` 返回 400「未知分类模型：v9」。
- 检测/分类输出的 sigmoid、softmax 口径本轮未再推翻 ver2.0 的实测结论；代码仍按「已激活」处理。

### 2.6 前端组件

#### 🟠 F-01 识别页不展示当前分类模型，文件选择框无标签

- 用户无法在上传前知道将使用 v1 还是 v2。
- 文件 `<input>` 无 `<label>` / `aria-label`（无障碍树里是空 textbox）。
- 无拖拽上传，识别中无进度。

#### 🟠 F-02 统计「识别次数」含 pending/processing，页面不展示这两项

- 接口返回 `pendingCount`、`processingCount`，`totalCount` 为四态之和。页面只显示「识别次数」和「成功 / 失败」。一旦出现卡住的 PROCESSING，三个数字会对不上。
- 本轮页面显示 58 次、成功 58 / 失败 0，与当时数据一致；口径隐患仍在。

#### 🟡 F-03 死状态 PENDING 仍出现在筛选里

- **本轮实测**：记录页选择「待处理」后列表为空。接口 `status=PENDING` 的 `totalElements=0`。
- 用户端、管理端筛选和 `format.js` 仍保留该选项。

#### 🟡 F-04 列表加载无请求序号，详情失败会盖住整页

- 识别页和记录详情有 `requestSerial`。记录列表、图鉴、统计粒度切换、图鉴详情 `watch(id)` 没有。快速翻页或快速切换鸟种时，后返回的旧请求可能覆盖新结果。
- 用户记录详情在删除/重试失败时把 `error` 提到整页，原来的详情消失。

#### 🟡 F-05 图鉴内容仍空，简介是英文标签句

- 管理端 100 种「示例图」列全部为「无」。
- 赤颈鸭详情：英文名、学名有值；简介为 `Reddish head sloping bill black breast`；分布为空；示例图「暂无示例图片」。接口取图返回 400。
- 演示时图鉴页信息量不足。后台上传示例图的功能已在，缺的是内容。

#### 🟡 F-06 其它前端问题

- 注册、改密仍无确认密码。
- 分页只有上一页/下一页。
- 管理端「全部记录」的时间输入在无障碍树中无名称。
- 用户记录详情坐标拆成 x1/y1/x2/y2 四列，识别页已改成 `(x1,y1) → (x2,y2)`，两处不一致。
- 检测框标签在左边缘可能被裁切（记录 #66 截图中框 1 标签贴左边）。
- `drawBoxes.js` 标签超出右边缘时不内收。
- 多框仍是同一深绿色。
- 记录列表不显示模型版本，对比 v1/v2 历史结果不方便。
- 手机 390 宽下侧栏（含 6 个管理入口）堆在首屏上方，无折叠菜单。见 `ver3-mobile-recognize.png`。
- `fetchMe` 已实现但从未调用。
- `PendingNote.vue` 无引用。

### 2.7 本轮确认仍有效的通过项（避免只报缺陷）

- 管理员登录、刷新后会话保持、退出回到登录页。
- 未登录访问 `/records` → `/login?redirect=/records`。
- 普通用户无管理菜单；直访 `/admin/users` 被重定向。
- 404 页可用。
- 用户管理已有用户名搜索（ver1.0 BUG-07 已修）。
- 记录筛选、详情画框、删除按钮、管理端独立详情（含用户名）可用。
- 非 multipart 上传返回 400「上传请求格式不正确」（ver1.0 BUG-01 已修）。
- 伪造 JPG、GIF 改后缀 → 400；>10MB → 413。
- 普通用户读管理员记录 → 400「识别记录不存在」。
- 图鉴一致性：匹配 100，缺失 0，名称不一致 0，多余 0。
- 模型切换写操作日志；测完当前模型已恢复为 v1。

---

## 3. 各模块测试明细

### 3.1 认证与权限

| 用例 | 结果 |
|---|---|
| admin 登录进入识别页，侧栏含模型管理 | 通过 |
| 错误会话：未登录进 `/records` 带 redirect | 通过 |
| 普通用户注册成功 | 通过（`v3user_762152`） |
| 普通用户 `GET /api/admin/models` | 403 |
| 普通用户 `POST /api/admin/models/v2/activate` | 403 |
| 未登录访问模型接口 | 401 |
| 普通用户读他人记录 | 400 |
| 本地篡改 role 后打开管理页 | UI 可进，接口 403 |
| 默认密钥伪造 admin 访问用户列表 | **失败（漏洞仍在，HTTP 200）** |

### 3.2 识别与记录

| 用例 | 结果 |
|---|---|
| 当前 v1 识别 `test.png` | 200，`self-trained-v1`，0 框（该图为天空样张） |
| 切到 v2 后再识别 | 200，`self-trained-v2` |
| 实拍赤颈鸭 + 当前 v1 | 200，2 框，主框误判噪鹃（记录 #66） |
| 同一张图 AI `clsModel=v2` | 200，2 框均为赤颈鸭 |
| 记录列表筛选 / 分页 | 通过，共 6 页 |
| 筛选「待处理」 | 空列表（死状态） |
| 详情画框、原图 blob 加载 | 通过 |
| 记录 #62 的 x2=3840 | 复现 clip 边界问题 |

### 3.3 图鉴、统计、后台

| 用例 | 结果 |
|---|---|
| 公开图鉴 100 种 | 通过 |
| 搜索赤颈鸭 | 命中 1 条 |
| 详情无示例图、无分布、英文简介 | 属内容问题，页面有降级文案 |
| 个人统计 / 全局统计 | 能渲染次数、鸟种条、按日趋势 |
| 用户列表 7 人，含本轮与往轮测试账号 | 通过 |
| 图鉴管理 100 种，示例图全无，清空按钮在 | 通过（未点清空） |
| 操作日志含本轮 SWITCH / DELETE | 通过 |
| 模型管理展示 v1/v2 均「已加载」，UI 切换有 confirm | 通过 |

### 3.4 上传与 AI 直连

| 输入 | 后端 :8080 | AI :8000 |
|---|---|---|
| 非 multipart | 400 | — |
| 伪造 JPG | 400 | — |
| GIF 改 .jpg | 400 | — |
| >10MB | 413 | 200 |
| GIF / WebP | （后端会拒） | 200 |
| 116KB / 6000×6000 PNG | **200** | （ver2.0 已证实可推理；本轮以后端放行为准） |
| `clsModel=v2` | 由后端按激活 key 传递 | 200，`self-trained-v2` |
| `clsModel=v9` | — | 400 |

### 3.5 UI 走查页面

登录、识别、记录、记录详情、图鉴、鸟种详情、统计、账号、用户、全部记录、图鉴管理、全局统计、模型管理、操作日志、404、普通用户识别页、移动端识别页。主流程页面均可打开，无阻断性白屏。

---

## 4. 与前两轮对比

### 4.1 ver1.0

| 编号 | 问题 | ver3.0 |
|---|---|---|
| BUG-01 | 非 multipart 上传 500 | ✅ 仍为 400 |
| BUG-02 | 无删除/重试 | ✅ 详情页仍有按钮 |
| BUG-03 | 用户记录无筛选 | ✅ 仍有筛选栏 |
| BUG-04 | 管理端详情跳用户视图 | ✅ 仍走 `/admin/records/:id` |
| BUG-05 | 鸟种不能删 | ✅ 管理页有删除；清空接口仍危险 |
| BUG-06 | 用户不能删 | ❌ 仍只能禁用 |
| BUG-07 | 用户管理无搜索 | ✅ 已有搜索框 |
| BUG-08 | 置信度口径 | ✅ 仍分列检测/分类置信度 |
| BUG-09 | 图鉴无图无简介 | ❌ 示例图仍全无；简介多为英文标签 |
| BUG-10 | 内存限流 | ❌ 仍在 |
| BUG-11 | JWT 在 localStorage | ❌ 仍在 |
| BUG-13 | 运行代码与仓库不一致 | ✅ 当前仓库前端已是完整实现 |
| UI-04~08 等 | 确认密码、分页、拖拽、移动端导航 | ❌ 仍在 |

### 4.2 ver2.0

| 编号 | 问题 | ver3.0 |
|---|---|---|
| SEC-01 | 默认 JWT 可伪造 admin | ❌ 本轮再次实测 200 |
| AI-01 | `/predict` 无输入上限 | ❌ GIF/WebP/超大文件仍 200 |
| AI-02 | 解压炸弹打穿后端 | ❌ 6000 像素 PNG 后端仍 200 |
| AI-03 | clip 到 width/height | ❌ 记录 #62 的 x2=3840 |
| B-01 | PROCESSING 孤儿 | ❌ 代码路径未改 |
| B-02 | PENDING 死状态 | ❌ 筛选仍暴露，结果为空 |
| B-03 | 一键清空图鉴 | ❌ 接口仍无 confirm；日志证明曾被调用 |
| B-05 | 安全校验仅 prod | ❌ 仍 `@Profile("prod")` |
| SEC-02/F-01 | redirect 未校验 | ⚠️ 代码未改；本轮两种 payload 未跳出本站 |
| F-02 | 框标签右缘裁切 | ❌ `drawBoxes.js` 仍不处理右缘 |

ver2.0 之后**新引入**的问题见 DB-01~03、B-03、MOD-01~04。

---

## 5. 优化建议（按优先级）

| 优先级 | 编号 | 建议 | 工作量 |
|---|---|---|---|
| **P0** | SEC-01 / SEC-02 | 更换 JWT 密钥；校验改为默认开启；去掉模板默认口令 | 1 小时 |
| **P1** | AI-01 / B-04 | AI 与后端同时限制大小、类型、像素；8000 不对宿主机暴露 | 半天 |
| **P1** | MOD-01 / MOD-02 | 默认激活 v2；识别页显示当前模型；评估 NMS 重复框 | 半天 |
| **P1** | B-03 / DB-01 | 切换前检查 loaded；单活约束 + 单条 UPDATE | 半天 |
| **P1** | B-01 | PROCESSING 超时回收；删除与推理互斥 | 半天 |
| **P2** | B-02 | 清空图鉴加确认参数或改路径 | 半小时 |
| **P2** | DB-02 / DB-03 | 记录写入模型 key；页面展示与 AI 实时配置对齐 | 半天 |
| **P2** | F-02 / F-05 | 统计展示处理中数量；补图鉴示例图与中文简介 | 内容 + 小改 |
| **P2** | SEC-04 | 启动拉取 `/auth/me` | 1 小时 |
| **P3** | AI-02 / AI-03 / F-03 / F-06 / SEC-03 / SEC-05 | clip、阈值、PENDING、确认密码、移动端导航、redirect、限流 | 2~3 天 |
| **P3** | AI-05 / B-08 | 更新 README 与训练策略文档中的过时描述 | 1 小时 |

建议的修复顺序：先堵默认密钥和上传炸弹，再把默认识别切到 v2 并给切换加保护，然后处理事务与清空接口，最后做展示和文档。

---

## 6. 测试遗留数据说明（请酌情清理）

1. **测试用户**（无法删除）：`v3user_762152`（密码 `password12`）。往轮账号 `qatester_*`、`qaui_643672` 仍在，且为启用状态。
2. **测试识别记录**：`#66` `bird_sample.jpg`（v1，两框，主框误判噪鹃）。可在「全部记录」删除。本轮其它探测记录 #63/#64/#65 已删。
3. **操作日志**：本轮产生模型切换、删除记录等日志，无额外敏感信息。
4. **模型状态**：测试结束时已恢复为 **v1**，与开始时一致。
5. **样张**：`test--ver3.0/testdata/bird_sample.jpg` 仅作对比，可保留。
6. admin 密码未改，仍为 `admin12345`。演示前应修改。

---

## 7. 附录

### 附录 A：截图索引（qa-tools/shots/）

| 文件 | 内容 |
|---|---|
| ver3-models.png | 模型管理页，当前 v1，v2 已加载 |
| ver3-records.png | 用户记录列表与筛选栏（含「待处理」） |
| ver3-pending-filter.png | 筛选「待处理」为空 |
| ver3-record-detail.png | 记录 #62 画框，框贴右边缘，x2=3840 |
| ver3-record-66b.png | 记录 #66：一只赤颈鸭两框，v1 主框标成噪鹃 |
| ver3-species-detail.png | 赤颈鸭图鉴：英文简介、无分布、无示例图 |
| ver3-mobile-recognize.png | 390 宽下侧栏占满首屏 |
| ver3-role-spoof.png | 普通用户本地改 role 后进入模型管理，接口 403 |

### 附录 B：关键实测摘录

```text
GET  /api/admin/models                         admin → 200 currentKey=v1
POST /api/admin/models/v2/activate             admin → 200 currentKey=v2
POST /api/recognitions                         切到 v2 后 → modelVersion=self-trained-v2
POST /api/admin/models/v1/activate             恢复 v1
GET  /api/admin/models                         user  → 403
POST /api/recognitions  bomb_6000.png          → 200
POST http://localhost:8000/predict  test.gif   → 200
POST http://localhost:8000/predict?clsModel=v9 → 400
GET  /api/recognitions?status=PENDING          → totalElements=0
伪造 admin Token + GET /api/admin/users        → 200
```

v1 / v2 对 `bird_sample.jpg` 的分类结果见 MOD-02。

### 附录 C：数据库表（本轮视角）

| 表 | 迁移 | 本轮关注点 |
|---|---|---|
| sys_user | V1 | 无删除路径；角色无 CHECK |
| species | V1 | class_id 唯一，中文名不唯一 |
| recognition_record | V1/V4 | 无模型 key、无 updated_at；PROCESSING 可孤儿 |
| detection_result | V1/V2/V5 | class_id 非 FK；置信度已拆 det/cls |
| operation_log | V3 | 模型切换 target_id 为空 |
| cls_model | V6 | 新表；active 无单活约束；展示字段不驱动推理 |

---

*报告由源码走查、浏览器实点、接口实测共同完成。🔴 / 🟠 结论均有本轮实测或代码定位支撑。未执行清空图鉴，未修改 admin 密码。*
