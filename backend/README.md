# 鸟类检测与识别系统后端

## 当前包含的骨架

- Spring Boot 3、Java 21、Maven。
- Spring Security + JWT 登录认证。
- 普通用户注册、登录、修改密码和当前用户信息。
- 修改密码或禁用账号后，旧 JWT 立即失效。
- `USER`、`ADMIN` 两种角色。
- 管理员用户列表和启用/禁用接口。
- 图片格式校验和本地文件存储。
- FastAPI `/predict` 调用客户端。
- 识别记录、检测结果持久化和个人历史查询。
- Flyway 数据库版本管理。

## 使用 Docker 启动（推荐）

在项目根目录执行：

```powershell
Copy-Item .env.example .env
docker compose up -d --build
```

启动后访问 `http://localhost:8080/api/health`。

默认管理员账号：

- 用户名：`admin`
- 密码：`admin12345`

这些是本地开发默认值。交给他人使用前，应在 `.env` 中修改 `MYSQL_ROOT_PASSWORD`、`JWT_SECRET` 和 `ADMIN_PASSWORD`。`ADMIN_PASSWORD` 只在数据库里还没有同名管理员时生效。

MySQL 数据保存在 Docker 卷 `bird_mysql_data`，上传图片保存在 `bird_uploads`。模拟推理服务随 Compose 启动，地址为 `http://localhost:8000`。

## 不使用 Docker 时

### 1. 创建 MySQL 数据库

```sql
CREATE DATABASE bird_detection
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;
```

无需手动执行建表 SQL。应用启动时 Flyway 会自动执行
`src/main/resources/db/migration` 中的迁移脚本。

### 2. 配置环境变量

PowerShell 示例：

```powershell
$env:DB_USERNAME="root"
$env:DB_PASSWORD="你的数据库密码"
$env:JWT_SECRET="请替换为至少32字节的随机密钥"
$env:ADMIN_USERNAME="admin"
$env:ADMIN_PASSWORD="至少8位的管理员初始密码"
$env:AI_SERVICE_URL="http://localhost:8000"
```

`ADMIN_PASSWORD` 只在数据库中不存在同名用户时生效。创建管理员后可在后续启动中不再设置该变量。

### 3. 构建和启动

```powershell
mvn clean test
mvn spring-boot:run
```

服务默认地址：`http://localhost:8080`。

生产环境启动时增加 `SPRING_PROFILES_ACTIVE=prod`。该配置没有默认 JWT 密钥，并且会拒绝开发用的默认密钥。`JWT_SECRET` 至少 32 字节，不能使用 `dev-only-change-this-jwt-secret-32-bytes`。

## 安全与错误响应

允许访问的前端地址由 `CORS_ALLOWED_ORIGINS` 配置，多个地址用英文逗号分隔，默认 `http://localhost:5173`。

上传图片同时检查扩展名、`Content-Type` 和文件内容，只接受 JPG、JPEG、PNG。单文件上限 10MB。分页 `size` 只允许 1 至 50。图片读取只接受上传目录内的相对路径。

同一用户名连续登录失败 5 次后，15 分钟内拒绝继续尝试。次数和窗口由 `LOGIN_MAX_FAILURES`、`LOGIN_FAILURE_WINDOW_MINUTES` 调整。

AI 服务连接超时默认 3 秒，读取超时默认 60 秒。调用失败后不自动重试，识别记录记为 `FAILED`，用户可以手动重新识别。

失败响应保留 `success` 和 `message`，并增加 `code`：

```json
{
  "success": false,
  "message": "用户名或密码错误",
  "code": "BAD_REQUEST"
}
```

`code` 可以是 `BAD_REQUEST`、`UNAUTHORIZED`、`FORBIDDEN`、`PAYLOAD_TOO_LARGE`、`TOO_MANY_REQUESTS`、`BAD_GATEWAY`、`INTERNAL_ERROR`。服务器异常会写入日志，响应正文只返回“服务器内部错误”。日志会去掉密码、JWT 和上传文件绝对路径。

## 备份

备份数据库：

```powershell
docker exec bird-mysql sh -c 'mysqldump -uroot -p"$MYSQL_ROOT_PASSWORD" bird_detection' > bird_detection.sql
```

恢复数据库前先停止写入：

```powershell
Get-Content bird_detection.sql -Raw | docker exec -i bird-mysql sh -c 'mysql -uroot -p"$MYSQL_ROOT_PASSWORD" bird_detection'
```

备份和恢复上传图片：

```powershell
docker cp bird-backend:/app/uploads ./uploads-backup
docker cp ./uploads-backup/. bird-backend:/app/uploads
```

不使用 Docker 时，用 `mysqldump` 备份 MySQL，并复制 `UPLOAD_DIR` 指向的目录。数据库备份和图片备份需要成对保存，否则识别记录会指向已经不存在的图片。

## 已有接口

### 公共接口

- `GET /api/health`
- `POST /api/auth/register`
- `POST /api/auth/login`

普通用户注册默认开放，注册后的角色固定为 `USER`。设置 `REGISTRATION_ENABLED=false` 可以关闭注册。管理员账号不能通过注册接口创建。

### 登录后接口

- `GET /api/auth/me`
- `POST /api/auth/password`

修改密码请求：

```json
{
  "oldPassword": "旧密码",
  "newPassword": "至少8位的新密码"
}
```

修改密码后，旧 JWT 立即失效，需要重新登录。退出登录由前端删除本地 token 完成，服务端不保存会话。
- `POST /api/recognitions`，使用 `multipart/form-data`，字段名为 `file`
- `GET /api/recognitions?page=0&size=10&status=SUCCESS&speciesName=白鹭&startTime=2026-11-01T00:00:00&endTime=2026-11-30T23:59:59`
- `GET /api/recognitions/{id}`
- `GET /api/recognitions/{id}/image`
- `DELETE /api/recognitions/{id}`
- `POST /api/recognitions/{id}/retry`

列表只返回当前用户的记录。`page` 从 0 开始，`size` 必须为 1 至 50。`status` 可以是 `PENDING`、`PROCESSING`、`SUCCESS`、`FAILED`。时间使用不带时区的 ISO 时间。响应中的 `imageUrl` 是接口地址，不包含磁盘路径。

图片接口返回图片内容。普通用户只能读取自己的图片；管理员可以按记录编号读取全部图片。访问他人记录时返回“识别记录不存在”。

删除记录会同时删除检测结果和磁盘原图。只有识别失败的记录可以重新识别，重新识别仍使用原来的图片。

请求头：

```text
Authorization: Bearer <登录返回的 token>
```

### 鸟种图鉴

公开接口不需要登录，只返回启用中的鸟种：

- `GET /api/species?keyword=白鹭&page=0&size=20`
- `GET /api/species/{id}`
- `GET /api/species/{id}/image`

`keyword` 会同时匹配中文名、英文名和学名。

管理员接口：

- `GET /api/admin/species`
- `POST /api/admin/species`
- `PUT /api/admin/species/{id}`
- `PUT /api/admin/species/{id}/status`
- `POST /api/admin/species/{id}/image`，字段名为 `file`
- `POST /api/admin/species/import`
- `GET /api/admin/species/consistency`

`classId` 必须与模型类别编号一致，且不能重复。导入会读取 AI 服务的 `/model-info`，已存在的类别不会被覆盖。识别结果单独保存 `classId` 和 `speciesName`，不关联图鉴主键，因此修改图鉴不会改写历史记录。

### 用户管理

- `GET /api/admin/users?username=zhang&enabled=true&page=0&size=20`
- `PUT /api/admin/users/{id}/status`

`username` 按包含关系匹配，`enabled` 可筛选启用或禁用账号。修改状态请求：

```json
{
  "enabled": false
}
```

### 全部识别记录

- `GET /api/admin/recognitions?username=zhang&speciesName=白鹭&status=SUCCESS&startTime=2026-11-01T00:00:00&endTime=2026-11-30T23:59:59&page=0&size=10`
- `GET /api/admin/recognitions/{id}`
- `GET /api/admin/recognitions/{id}/image`
- `DELETE /api/admin/recognitions/{id}`

管理员可以查看和删除任意用户的记录。删除时会同时删除检测结果和磁盘原图。

### 操作日志

- `GET /api/admin/operation-logs?page=0&size=20`

启用或禁用用户、新增、修改、启用或禁用鸟种、上传示例图片、导入模型类别、删除识别记录时会记录操作者、操作类型、目标和时间。

## 统计

- `GET /api/statistics?granularity=day`
- `GET /api/admin/statistics?granularity=month`

`granularity` 可以是 `day` 或 `month`。普通用户只统计自己的记录，管理员接口统计全部用户。

鸟种次数按检测框计算：同一张图片里的两只白鹭计为 2，只统计识别成功的检测结果。识别趋势按识别记录计数，没有记录的日期不会补 0。没有推理耗时数据时，`averageInferenceTimeMs` 为 `null`。

`speciesCounts` 可直接作为柱状图数据，`trend` 可直接作为折线图数据。

## AI 服务约定

后端会向 `${AI_SERVICE_URL}/predict` 上传 `file`，预期响应：

```json
{
  "success": true,
  "inferenceTimeMs": 286,
  "modelVersion": "yolo-bird-v1",
  "detections": [
    {
      "classId": 3,
      "speciesName": "白鹭",
      "confidence": 0.91,
      "bbox": {
        "x1": 420,
        "y1": 180,
        "x2": 820,
        "y2": 760
      }
    }
  ]
}
```

模拟服务位于 `bird-ai-service`。单独启动后端时，把 `AI_SERVICE_URL` 设置为 `http://localhost:8000`。
