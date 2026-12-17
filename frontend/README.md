# 鸟类检测与识别前端

Vue 3 + Vite。页面对接 Spring Boot 的 `/api`，开发时由 Vite 把 `/api` 代理到 `http://localhost:8080`。

## 启动

```bash
cd bird-detection-frontend
npm install
npm run dev
```

浏览器打开 `http://localhost:5173`。后端需要已经在 8080 端口启动。

## 现在能用的页面

- 登录、注册、修改密码
- 上传图片并在本地预览上画检测框
- 我的识别记录和详情
- 管理员查看用户、启用或禁用用户

图鉴、统计、全部记录和图鉴管理只搭了页面，对应后端接口还没做，页面上不会填假数据。

开发顺序见仓库根目录的 `前端开发清单.md`。
