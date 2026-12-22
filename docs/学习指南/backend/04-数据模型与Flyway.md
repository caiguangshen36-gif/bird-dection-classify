# 04 · 数据模型与 Flyway

> 对照阅读：`src/main/resources/db/migration/V1__init_schema.sql` ~ `V7__cls_model_single_active.sql`，
> 以及 `user/`、`recognition/`、`species/`、`admin/`、`model/` 里的实体类。

## 4.1 总览：6 张表的关系

```mermaid
erDiagram
    SYS_USER ||--o{ RECOGNITION_RECORD : "发起"
    SYS_USER ||--o{ OPERATION_LOG : "操作"
    RECOGNITION_RECORD ||--o{ DETECTION_RESULT : "包含检测框"
    SPECIES ||--o| SPECIES : "（图鉴独立存在，与检测结果只靠 classId 逻辑对齐，无外键）"

    SYS_USER {
        BIGINT id PK
        VARCHAR username UK
        VARCHAR password_hash
        INT credentials_version
        VARCHAR role
        BOOLEAN enabled
    }
    RECOGNITION_RECORD {
        BIGINT id PK
        BIGINT user_id FK
        VARCHAR original_name
        VARCHAR stored_path
        VARCHAR status
        INT detection_count
        BIGINT inference_time_ms
        VARCHAR model_version
    }
    DETECTION_RESULT {
        BIGINT id PK
        BIGINT recognition_record_id FK
        INT class_id
        VARCHAR species_name
        DECIMAL confidence
        DECIMAL x1 y1 x2 y2
    }
    SPECIES {
        BIGINT id PK
        INT class_id UK
        VARCHAR chinese_name
        VARCHAR english_name
        VARCHAR scientific_name
        TEXT description
        TEXT distribution
        VARCHAR example_image
        BOOLEAN enabled
    }
    OPERATION_LOG {
        BIGINT id PK
        BIGINT operator_id FK
        VARCHAR operation
        VARCHAR target_type
        BIGINT target_id
        VARCHAR detail
    }
```

六张表的分工：

| 表 | 一句话职责 |
| --- | --- |
| `sys_user` | 账号：登录凭证、角色、启用状态、防旧 token 的版本号 |
| `recognition_record` | 一次“上传识别”的主记录（1 条 = 1 张图） |
| `detection_result` | 这张图里的每一个检测框（1 条 = 1 只鸟） |
| `species` | 鸟种图鉴（中文名/学名/简介/示例图），独立于识别结果 |
| `operation_log` | 管理员操作审计 |
| `cls_model` | 分类模型目录（v1/v2），记录当前激活哪个模型（V6 新增，V7 加单活约束） |

## 4.2 实体 → 表的映射约定（JPA）

对照 `user/User.java` 学这几个注解：

- `@Entity` + `@Table(name = "sys_user")`：表名显式指定（`user` 在 MySQL 里接近保留字，加前缀最稳）；
- `@Id @GeneratedValue(strategy = IDENTITY)`：主键用 MySQL 自增；
- `@Column(name = "password_hash", nullable = false, length = 100)`：**Java 驼峰 ↔ 数据库下划线**的自动映射，显式写 name 更清晰；
- `@Enumerated(EnumType.STRING)`：枚举存字符串（`SUCCESS` 而不是 `0`）——可读性优先，毕设演示时数据库直接可看；
- `@PrePersist` / `@PreUpdate`（`User` 第 56-65 行）：保存/更新前自动填 `createdAt` / `updatedAt`，业务代码不用管时间戳；
- `@ManyToOne(fetch = LAZY)`（`RecognitionRecord.user`、`DetectionResult.recognitionRecord`）：默认延迟加载，配合 `open-in-view: false` 避免 N+1。

`ddl-auto: validate` 的含义再强调一次：**Hibernate 启动时只比对实体与表结构是否一致，不一致直接启动失败**。也就是说：**改表结构唯一正确的方式是写 Flyway 迁移脚本**，而不是手动改库。

## 4.3 每张表的字段精讲

### 4.3.1 sys_user（V1 第 1-13 行）

- `credentials_version INT NOT NULL DEFAULT 1`：第二章讲过的“旧 token 立即失效”依据；
- `role VARCHAR(20) DEFAULT 'USER'`：只有 `USER` / `ADMIN`；
- `enabled BOOLEAN DEFAULT TRUE`：管理员禁用账号用；
- `last_login_at DATETIME(6)`：管理后台展示“最后登录”用；
- `updated_at ... ON UPDATE CURRENT_TIMESTAMP(6)`：数据库层面兜底更新时间（实体里也有 `@PreUpdate`，双保险）。

### 4.3.2 recognition_record（V1 第 30-46 行）

- `original_name`：原始文件名（仅展示/下载命名），**不代表磁盘真实文件名**；
- `stored_path`：相对路径如 `2026/12/uuid.jpg`，长度 500 足够；
- `status VARCHAR(20)`：状态机四值；
- `detection_count`：冗余字段——列表页不用 count 子查询就能显示“检出 3 只”；
- `inference_time_ms` / `model_version`：推理耗时与模型版本快照，统计与审计用；
- 外键 `user_id → sys_user(id)`，复合索引 `(user_id, created_at)` 服务“我的历史”分页，`idx_recognition_status` 服务按状态过滤。

### 4.3.3 detection_result（V1 第 48-63 行）

- `recognition_record_id` 外键 + **`ON DELETE CASCADE`**：删记录时数据库自动删检测框（代码里也显式先删，双保险）；
- `class_id` + `species_name`：**刻意冗余**。为什么不外键到 `species.id`？因为图鉴会被管理员修改（改名、禁用、甚至删），而识别结果是**历史事实**，当时识别成什么就该永远显示什么。冗余两个字段换来“图鉴可变、历史不可变”；
- 数值精度：`confidence DECIMAL(7,6)`（最大 9.999999），坐标 `DECIMAL(12,4)`（精确到 0.0001 像素）。用 `DECIMAL` 而不是 `FLOAT`，避免二进制浮点误差污染画框显示；
- 索引 `(recognition_record_id)`、`(class_id)`，V2 又补了 `(species_name)`——服务统计与按鸟种筛选。

### 4.3.4 species（V1 第 15-28 行）

- `class_id INT UNIQUE`：与分类模型编号一一对应，**图鉴与模型的桥**；
- 文本字段 `TEXT`（简介、分布），示例图只存相对路径（和识别记录一个套路）；
- `enabled`：下架一个鸟种而不删除。

### 4.3.5 operation_log（V3）

- `operator_id` 外键到用户；`operation` 存操作类型字符串（如 `DELETE_RECOGNITION`、`UPDATE_USER_STATUS`）；`target_type` + `target_id` 定位被操作对象（用户/鸟种/记录）；`detail` 给人看的描述（最长 500，服务端截断）。

## 4.4 Flyway：数据库的 Git

`application.yml` 里 `spring.flyway.enabled: true`，启动时 Flyway 按文件名顺序执行 `db/migration/` 下的脚本，并在 `flyway_schema_history` 表里记账。V1→V7 的演进史就是项目功能的演进史：

| 脚本 | 干了什么 |
| --- | --- |
| `V1__init_schema.sql` | 建 4 张核心表 + 基础索引 |
| `V2__detection_species_index.sql` | 给 `species_name` 加索引（后来发现统计/筛选要按鸟种查） |
| `V3__operation_log.sql` | 新增操作日志表（管理后台审计需求） |
| `V4__statistics_indexes.sql` | 给统计查询补索引 |
| `V5__detection_split_confidence.sql` | 把综合置信度拆成 `det_conf` / `cls_conf` 两列 |
| `V6__cls_model.sql` | 新增 `cls_model` 表（分类模型目录 + 激活标记，配合后台切换 v1/v2） |
| `V7__cls_model_single_active.sql` | `cls_model` 加单活约束（生成列 `active_flag` + 唯一索引）；默认激活 v2 |

**铁律**：

1. **已执行的迁移脚本永远不改**——改了会导致校验和（checksum）不一致，Flyway 启动报错。正确姿势是加 `V8__xxx.sql`；
2. 想加一张表/一个字段？写迁移脚本，同时改实体类，`validate` 会自动帮你检查两边是否一致；
3. 测试环境（`application-test.yml`）**关闭 Flyway**，改用 Hibernate `create-drop` 按实体直接建表——测试不需要迁移史。

## 4.5 一个贯穿全局的设计：数据库与磁盘的分工

- 数据库存**相对路径**（`stored_path`、`example_image`），磁盘存**文件**；
- 所以备份要**成对**：`mysqldump` 的 SQL + `uploads/` 目录（backend/README.md 的“备份”一节专门强调：只备一半会导致记录指向不存在的图）；
- 删除也成对：先删 DB 记录，再删磁盘文件（第三章 3.7）。

## 本章小结

- 6 张表：账号、识别记录、检测框、图鉴、操作日志、分类模型目录；关系：用户 1→N 记录 1→N 检测框；图鉴**无外键**独立存在。
- 关键设计：`detection_result` 冗余 `classId/speciesName`（历史不可变）、`credentialsVersion`（token 失效）、`storedPath` 相对路径（可迁移）。
- Flyway 管 schema 演进，规则：只增不改；Hibernate 只 validate 不建表。
- 加字段的正确姿势 = 新迁移脚本 + 改实体，两者缺一不可。

**下一章**：[05-图鉴统计与后台管理](05-图鉴统计与后台管理.md) —— 图鉴怎么和模型保持一致、统计数字的口径、管理员能干什么。
