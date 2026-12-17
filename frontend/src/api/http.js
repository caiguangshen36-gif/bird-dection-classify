import axios from 'axios'
import router from '../router'
import { useAuthStore } from '../stores/auth'

const http = axios.create({
  baseURL: '/api',
  timeout: 20000,
})

http.interceptors.request.use((config) => {
  const auth = useAuthStore()
  if (auth.token) {
    config.headers.Authorization = `Bearer ${auth.token}`
  }
  return config
})

http.interceptors.response.use(
  (response) => {
    const body = response.data
    if (body && !(body instanceof Blob) && body.success === false) {
      return Promise.reject(new Error(body.message || '请求失败'))
    }
    return body
  },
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
  },
)

async function resolveErrorMessage(error) {
  const status = error.response?.status
  if (error.config?.imageRequest) {
    if (status === 404 || status === 501) return '原图暂时无法读取'
    if (status === 403) return '没有权限查看这张图片'
  }
  const data = error.response?.data
  if (data instanceof Blob) {
    try {
      const parsed = JSON.parse(await data.text())
      if (parsed?.message) return parsed.message
    } catch {
      // 错误响应不是 JSON 时，使用下面的通用提示。
    }
  } else if (data?.message) {
    return data.message
  }
  if (error.code === 'ECONNABORTED') return '请求超时，请稍后重试'
  if (status === 404) return '请求的内容不存在'
  return '无法连接服务器，请稍后重试'
}

export default http
