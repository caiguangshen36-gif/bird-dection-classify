# 03 · 登录态：Pinia 与 localStorage

> 对照阅读：`frontend/src/stores/auth.js`（52 行，本章主角）、
> `frontend/src/views/LoginView.vue`、`frontend/src/views/RegisterView.vue`。

## 3.1 问题：刷新页面后，登录态为什么还在？

Vue 的 Pinia store 存在**内存**里，刷新页面内存就没了。但实际使用中刷新后依然处于登录状态——因为 `stores/auth.js` 在 state 初始化时就**从 localStorage 读回**了数据：

```js
const USER_KEY = 'bird-user'
const TOKEN_KEY = 'bird-token'

state: () => ({
  token: localStorage.getItem(TOKEN_KEY) || '',   // 第 17 行：启动即从磁盘恢复
  user: readUser(),                                // 第 18 行：读缓存用户信息
}),
```

`readUser()`（第 7-13 行）还包了 try/catch：localStorage 里的 `bird-user` 若是坏 JSON（用户手改、旧版本数据），解析失败就返回 null，**不会让整个应用崩溃**——读外部存储永远要防御。

持久化方向是**单向的**：只在 `setSession`（写）和 `clear`（删）两个 action 里同步 localStorage。store 是唯一真相源，localStorage 只是它的“磁盘镜像”。这比到处读写 localStorage 安全得多。

## 3.2 store 的五要素

`defineStore('auth', {...})` 定义了：

| 部分 | 内容 | 说明 |
| --- | --- | --- |
| `state` | `token`、`user` | 初始值来自 localStorage |
| `getters` | `isLoggedIn` / `isAdmin` / `displayName` | **派生状态**，不单独存储，随 state 自动更新。`isLoggedIn = Boolean(token)`——有 token 就算登录；`isAdmin = user?.role === 'ADMIN'`（可选链 `?.` 防 user 为 null） |
| `actions` | `setSession` / `clear` / `login` / `register` / `fetchMe` | 业务动作，内部调用 api 层 |

`useAuthStore()` 可以在**任何地方**调用（组件、路由守卫、axios 拦截器），只要在 `main.js` 里 `app.use(createPinia())` 过。这就是它贯穿第 2 章守卫、第 4 章拦截器、各页面的原因。

## 3.3 登录流程：三层接力

以 LoginView 的 `submit()`（第 41-52 行）为例，一次登录穿过三层：

```mermaid
sequenceDiagram
    participant V as LoginView
    participant S as authStore (Pinia)
    participant A as api/auth.js
    participant H as http.js 拦截器
    participant B as 后端

    V->>S: auth.login(form)
    S->>A: loginRequest(payload) → POST /api/auth/login
    A->>H: http.post(...)
    H->>H: 请求拦截器：带上 token（此时还没有）
    H->>B: POST /auth/login
    B-->>H: {success:true, data:{token, user}}
    H->>H: 响应拦截器：校验 success → 返回 body
    H-->>A: body
    A-->>S: body
    S->>S: setSession：写入 state + localStorage
    S-->>V: 完成
    V->>V: router.push(redirect 或 /recognize)
```

关键代码（LoginView 第 44-51 行）：

```js
try {
  await auth.login(form)
  router.push(typeof route.query.redirect === 'string' ? route.query.redirect : '/recognize')
} catch (exception) {
  error.value = exception.message        // ← 异常已被拦截器“归一化”成 Error
} finally {
  submitting.value = false               // ← 无论成败都解除按钮禁用
}
```

- **redirect 续程**：第 2 章守卫把 `?redirect=/records/12` 放进 URL，这里读出来跳回去；`typeof === 'string'` 的判断防的是 query 参数为数组的边界情况；
- **`submitting` 防连点**：提交期间按钮禁用（模板第 18 行 `:disabled="submitting"`），按钮文案“登录中/登录”随状态切换——所有表单页都是这套模式；
- **错误显示**：catch 里直接 `error.value = exception.message`——为什么拿到的直接是中文文案？因为第 4 章讲的响应拦截器已经把各种失败统一转成了 `new Error(中文message)`。

## 3.4 注册：前端校验 + 后端校验的双保险

RegisterView 的 `submit()`（第 44-63 行）：

```js
if (!/^[a-zA-Z0-9_]+$/.test(form.username)) {
  error.value = '用户名只能包含字母、数字和下划线'
  return
}
```

前端有两层校验，加上后端 Bean Validation，一共三层：

| 层 | 例子 | 特点 |
| --- | --- | --- |
| HTML 属性 | `minlength="8" maxlength="64"`（模板第 18 行） | 浏览器原生提示，零代码 |
| JS 逻辑 | 用户名正则（第 46-49 行）、改密码新旧相同（AccountView） | 即时反馈，不发请求 |
| 后端 | `@Pattern`/`@Size` 等 | **最终权威**，前端可绕过 |

顺序理念：前端校验为了**体验**（快速反馈、省一次请求），后端校验为了**正确**（防直接调接口）。前端永远不能只靠自己的校验。

注册成功后（第 52-57 行）直接 `auth.register()` → store 里 `setSession(body.data.token, body.data.user)` → `router.push('/recognize')`——**注册即登录**，与后端行为一致。

## 3.5 fetchMe：登录态的用户信息怎么保持新鲜

`fetchMe()`（第 46-50 行）调 `GET /auth/me`，把返回的 user 写回 store 和 localStorage。它在本项目当前页面里没有被主动调用（登录/注册返回的 user 已写入），但这是一个**标准钩子**：如果 user 信息可能被后端改动（昵称等），应用启动时调一次 `fetchMe()` 就能校正本地缓存。读代码时注意区分：**token 来自登录接口，user 可来自 /me**。

## 3.6 退出与登录态的三种消失方式

| 场景 | 谁动手 | 结果 |
| --- | --- | --- |
| 用户点退出 | `auth.clear()`（AppLayout 第 43-46 行） | 清 store + localStorage，跳登录页 |
| 改密码成功 | `auth.clear()`（AccountView 第 53 行） | 同上，并带 `notice` 提示 |
| 任意请求返回 401 | **http.js 拦截器**（第 4 章） | 自动 clear + 跳登录页（带 redirect） |

改密码后必须主动 clear，因为后端已把旧 token 作废（`credentialsVersion + 1`，见后端第 2 章）——前端主动清一遍是让用户立刻回到登录页，而不是等下一个请求 401 再被动踢出。

## 本章小结

- 登录态 = Pinia store（内存真相源）+ localStorage（磁盘镜像，启动时恢复）。
- getters 是派生状态：`isLoggedIn`/`isAdmin`/`displayName` 都由 token/user 算出。
- 登录是三层接力：页面 → store action → api 函数 → axios 拦截器；错误被拦截器归一化成中文 Error。
- 校验三层：HTML 属性（体验）→ JS 逻辑（体验）→ 后端（权威）。
- 登录态消失三种方式：用户退出、改密码主动清、401 被动清——后两种都呼应后端“旧 token 立即失效”的设计。

**下一章**：[04-HTTP层：axios拦截器与API封装](04-HTTP层：axios拦截器与API封装.md) —— 401 自动跳登录是怎么实现的？图片请求为什么特殊处理？
