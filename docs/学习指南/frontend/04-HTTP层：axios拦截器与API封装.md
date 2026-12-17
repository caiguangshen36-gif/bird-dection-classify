# 04 · HTTP 层：axios 拦截器与 API 封装

> 对照阅读：`frontend/src/api/http.js`（63 行，本章主角）、`api/auth.js`、`api/recognition.js`、`api/admin.js`。

这一层是前端最“值钱”的代码：它把“和服务器打交道”的所有脏活集中在一个文件，页面组件因此可以写得像在调用本地函数一样干净。

## 4.1 axios 实例：一个统一的“接线员”

```js
const http = axios.create({
  baseURL: '/api',        // 所有请求自动加 /api 前缀
  timeout: 20000,         // 默认 20 秒超时
})
```

`baseURL: '/api'` 配合 Vite 代理（第 1 章）：代码里写 `http.get('/recognitions')`，实际发出的是 `http://localhost:5173/api/recognitions`，被 Vite 转发到 `http://localhost:8080/api/recognitions`。生产环境只要宿主服务器做同样的 `/api` 反代，**前端代码一行不用改**——这就是 baseURL 用相对路径的意义。

## 4.2 请求拦截器：出门前自动带证件

```js
http.interceptors.request.use((config) => {
  const auth = useAuthStore()
  if (auth.token) {
    config.headers.Authorization = `Bearer ${auth.token}`
  }
  return config
})
```

每个请求发出前，自动从 store 取 token 塞进 `Authorization` 头。**页面代码完全不用关心 token**——这是横切关注点（cross-cutting concern）的教科书处理：登录相关的逻辑只写一次，不散落在 12 个页面里。

## 4.3 响应拦截器：两大职责

### 职责一：拆包装 + 认失败（成功分支）

```js
(response) => {
  const body = response.data
  if (body && !(body instanceof Blob) && body.success === false) {
    return Promise.reject(new Error(body.message || '请求失败'))
  }
  return body
}
```

- 后端统一响应是 `{success, message, data, code}`，拦截器把外壳剥掉，**页面拿到的直接是 body**（所以页面代码里是 `body.data.xxx`）；
- 防御性检查 `success === false`：正常情况下后端失败会用非 2xx 状态码（走错误分支），但若有接口用 200 返回 `success:false`，这里也能兜住——**不信任单一约定**；
- `!(body instanceof Blob)`：图片请求的响应体是二进制 Blob，不能当对象解包——这个判断避免了“把图片当 JSON 检查”的 bug。

### 职责二：错误归一化 + 401 全局处理（错误分支）

```js
async (error) => {
  const status = error.response?.status
  const message = await resolveErrorMessage(error)
  if (status === 401) {
    const auth = useAuthStore()
    auth.clear()
    const current = router.currentRoute.value
    if (current.path !== '/login') {
      router.push({ path: '/login', query: { redirect: current.fullPath } })
    }
  }
  return Promise.reject(new Error(message))
}
```

- 任何失败（网络断、超时、4xx、5xx）都变成 `Promise.reject(new Error(中文message))`——所以页面里 `catch (exception) { error.value = exception.message }` 拿到的永远是干净的中文文案，**错误展示逻辑零散落**；
- **401 全局登出**：token 过期/被作废时，清登录态并跳登录页，带 `redirect` 续程。`current.path !== '/login'` 防的是登录页本身的 401（密码错误后端返回的是 400，不是 401，所以这个判断是双保险）；
- 拦截器里用 `useAuthStore()`、`useRouter()` 都没问题，因为 Pinia/Router 的实例在模块外部已安装好——这是 Vue 3 组合式设计的便利。

## 4.4 错误文案的解析优先级（resolveErrorMessage）

第 41-61 行，一个函数把“五花八门的失败”翻译成“一句人话”，顺序即优先级：

| 优先级 | 场景 | 文案 |
| --- | --- | --- |
| 1 | 图片请求（`error.config.imageRequest`）404/501 | “原图暂时无法读取” |
| 2 | 图片请求 403 | “没有权限查看这张图片” |
| 3 | 错误体是 JSON（Blob 场景） | 解析出 `parsed.message` |
| 4 | 错误体直接有 message | `data.message`（后端 `ApiResponse.error` 的 message） |
| 5 | 超时（`error.code === 'ECONNABORTED'`） | “请求超时，请稍后重试” |
| 6 | 404 | “请求的内容不存在” |
| 7 | 兜底 | “无法连接服务器，请稍后重试” |

两个细节值得学：

- **Blob 错误体**：图片请求设置了 `responseType: 'blob'`，错误响应也会是 Blob。代码用 `await data.text()` 读出再 `JSON.parse`，并 try/catch 兜底（有些服务器错误体不是 JSON）——处理二进制响应时连错误都要特殊对待；
- **`imageRequest` 自定义配置**：axios 允许在 config 里挂任意自定义字段（`config.imageRequest = true`），拦截器读它来做个性化文案。这是“用元数据给横切逻辑传递上下文”的常用技巧。

## 4.5 三个 API 模块：薄封装的艺术

`api/auth.js`、`api/recognition.js`、`api/admin.js` 都很薄，只做两件事：**起个有意义的名字** + **固化参数形态**：

```js
// api/recognition.js
export function recognize(file) {
  const form = new FormData()
  form.append('file', file)                     // multipart 字段名必须与后端 @RequestPart("file") 一致
  return http.post('/recognitions', form, { timeout: 120000 })
}

export async function fetchRecordImage(id) {
  const blob = await http.get(`/recognitions/${id}/image`, {
    responseType: 'blob',     // 关键：拿二进制
    timeout: 30000,
    imageRequest: true,       // 关键：告诉拦截器这是图片请求
  })
  const type = blob?.type || ''
  if (!(blob instanceof Blob) || type.includes('json') || type.startsWith('text/')) {
    throw new Error('原图暂时无法读取')
  }
  return blob
}
```

超时策略是**按业务定制的**（这是好习惯）：

| 请求 | 超时 | 理由 |
| --- | --- | --- |
| 默认 | 20s | 常规接口足够 |
| `recognize` | **120s** | 模型推理慢，后端读超时都给了 60s |
| `fetchRecordImage` | 30s | 图片传输比 JSON 大，但不需要等推理 |

注意 `recognize` 传 `{ timeout: 120000 }` 覆盖了实例默认值——axios 支持“实例默认 + 请求级覆盖”两级配置。而 `fetchRecordImage` 里拿到 blob 后还要**再次确认**它真的是图片：如果后端把 JSON 错误返回成了 200（比如某些代理），`type.includes('json')` 能识破并转成友好错误——**对二进制响应的内容类型永远要防御**。

`api/admin.js` 目前只有 `listUsers` 和 `updateUserStatus` 两个函数——管理端的 records/species 接口还没接入，和第 7 章的占位页呼应。

## 4.6 全链路图：一次失败请求的旅程

```mermaid
sequenceDiagram
    participant P as 页面
    participant A as api/*.js
    participant H as http.js 拦截器
    participant B as 后端

    P->>A: recognize(file)
    A->>H: http.post('/recognitions', form, {timeout:120000})
    H->>H: 请求拦截器：附加 Bearer token
    H--xB: POST /api/recognitions（经 Vite 代理）
    B--xH: HTTP 502 {success:false, code:BAD_GATEWAY, message:...}
    H->>H: resolveErrorMessage → "AI 推理服务暂时不可用"
    H->>H: 非 401，跳过登出逻辑
    H--xA: Promise.reject(Error(中文文案))
    A--xP: 异常抛出
    P->>P: error.value = exception.message → 页面显示
```

## 本章小结

- axios 实例统一 baseURL/timeout；请求拦截器负责带 token；响应拦截器负责拆包装、认失败、归一化错误、全局处理 401。
- 页面组件因此可以只写 `try/catch` 和中文提示，完全不感知 HTTP 细节。
- 图片请求的四个特殊点：`responseType:'blob'`、`imageRequest` 标记、Blob 错误体解析、内容类型二次防御。
- 超时按业务定制：识别 120s > 图片 30s > 默认 20s。

**下一章**：[05-识别页与Canvas画框](05-识别页与Canvas画框.md)（核心）—— 框是怎么准确画在原图上的？竞态又是怎么防的？
