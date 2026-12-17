# 前端模块学习指南（frontend）

> 目标：带你把 `frontend/`（Vue 3 + Vite + Pinia + Vue Router + Axios）从头到尾啃一遍。
> 每一章都指向真实代码（文件 + 行号）。建议 IDE 与文档并排，读完一章就看对应代码。
> 全部读完并完成 [08-自查清单.md](08-自查清单.md)，就算“吃透”了。

## 这个前端在项目里的位置

```
浏览器 (Vue3 SPA, frontend/)
   │  dev: Vite 代理 /api → http://localhost:8080
   ▼
Spring Boot 后端 (backend/)  ──▶ FastAPI ai-service ──▶ YOLO 模型
```

前端是**单页应用（SPA）**：只有一份 HTML，页面切换由 Vue Router 在浏览器内完成，数据全靠 `/api/**` 接口获取。它不直接连 AI 服务、不碰数据库，只和后端对话。

## 代码规模与特征（先说结论）

- 约 30 个文件：12 个页面视图 + 3 个 API 模块 + 1 个 Pinia store + 3 个工具函数 + 2 个组件 + 1 个布局；
- **没有 UI 组件库**（无 Element Plus / Ant Design），全部样式是手写的 `src/styles/base.css`（476 行设计系统）——这对学习反而是好事，每个像素都有来源；
- **没有测试**（无 vitest/jest）——和 backend 形成对比，这是本模块可以进步的地方（自查清单里有动手题）；
- 有 4 个页面是**占位页**（图鉴、统计、管理端记录、图鉴管理），而后端接口其实**已经就绪**——接入它们是你学完后最好的实战题。

## 学习路线（建议顺序）

| 章节 | 内容 | 核心问题 |
| --- | --- | --- |
| [01-技术栈与项目骨架](01-技术栈与项目骨架.md) | Vite/Vue3/Pinia/Router 各自干什么、入口链路、目录地图 | 页面是怎么“跑起来”的？ |
| [02-路由守卫与布局](02-路由守卫与布局.md) | 路由表、meta 标记、beforeEach 三种拦截、AppLayout | 未登录怎么被踢到登录页？ |
| [03-登录态：Pinia 与 localStorage](03-登录态：Pinia与localStorage.md) | store 设计、持久化、登录/注册/改密码流程 | 刷新页面后登录态为什么还在？ |
| [04-HTTP层：axios拦截器与API封装](04-HTTP层：axios拦截器与API封装.md) | axios 实例、请求/响应拦截器、错误归一化、超时策略 | 401 时为什么自动跳登录？ |
| [05-识别页与Canvas画框](05-识别页与Canvas画框.md)（核心） | 文件校验→预览→提交→Canvas 画框全流程 | 检测框是怎么准确画在原图上的？ |
| [06-记录列表与详情](06-记录列表与详情.md) | 分页、详情加载、blob 图片、FAILED 处理 | 详情页怎么应对路由参数变化？ |
| [07-账号管理页与占位模式](07-账号管理页与占位模式.md) | 改密码流程、用户启停、PendingNote 占位设计 | 改密码后前端怎么配合“旧 token 失效”？ |
| [08-自查清单](08-自查清单.md) | 45 个检验题 + 动手题 | 我真的懂了吗？ |

**建议的啃法**：先把前端跑起来（见下），然后按顺序读；第五章（识别页）建议打开浏览器开发者工具，边上传图片边看 Network 面板里的请求。

## 先把前端跑起来

前置：后端已在 8080 端口运行（`docker compose up -d mysql ai backend` 或本地 `mvn spring-boot:run`）。

```powershell
cd frontend
npm install
npm run dev      # http://localhost:5173
```

打开 http://localhost:5173，用 `admin / admin12345`（或注册新账号）登录。

开发时 Vite 会把 `/api/**` 请求代理到 `http://localhost:8080`（`vite.config.js` 第 6-14 行），所以前端代码里写 `baseURL: '/api'` 即可，无需关心后端地址。

## 也有一个网页版

浏览器带侧边栏导航的聚合版：[index.html](index.html)（含 Mermaid 图，需联网加载绘图库；断网时图退化为文字）。

## 代码引用约定

所有路径相对 [frontend/](../../../frontend/) 目录，例如 `src/stores/auth.js` 指
`frontend/src/stores/auth.js`。后端知识是本章前置：不懂 `ApiResponse`、JWT、`credentialsVersion` 的话，先回去看
[../backend/README.md](../backend/README.md)。
