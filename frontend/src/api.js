import axios from 'axios'
import { ElMessage } from 'element-plus'
import router from './router'
import { clearSession } from './store'

const http = axios.create({ baseURL: '/api', timeout: 15000 })

http.interceptors.request.use((c) => {
  const t = localStorage.getItem('token')
  if (t) c.headers.Authorization = 'Bearer ' + t
  return c
})

http.interceptors.response.use(
  (res) => {
    if (res.config.responseType === 'blob') return res.data
    const b = res.data
    if (b.code !== 200) {
      if (b.code !== 409) {
        ElMessage.error(b.msg || '请求失败')
      }
      return Promise.reject(b)
    }
    return b.data
  },
  (err) => {
    if (err.response && err.response.status === 401) {
      clearSession()
      router.push('/login')
      ElMessage.error('登录已失效，请重新登录')
    } else {
      ElMessage.error('网络错误，请检查后端是否已启动')
    }
    return Promise.reject(err)
  }
)

export default http
