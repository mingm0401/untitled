import axios from 'axios'
import { ElMessage } from 'element-plus'

const api = axios.create({ baseURL: '/api', timeout: 10000 })

// 请求拦截器：自动带 token
api.interceptors.request.use(config => {
  const token = localStorage.getItem('token')
  if (token) config.headers.Authorization = `Bearer ${token}`
  return config
})

// 响应拦截器
api.interceptors.response.use(res => {
  const data = res.data
  if (data.code === 401) {
    localStorage.removeItem('token')
    localStorage.removeItem('adminUser')
    window.location.href = '/login'
    return Promise.reject(data)
  }
  if (data.code !== 200) {
    ElMessage.error(data.msg || '失败')
    return Promise.reject(data)
  }
  return data
}, err => {
  if (err.response?.status === 401) {
    localStorage.removeItem('token')
    localStorage.removeItem('adminUser')
    window.location.href = '/login'
  } else {
    ElMessage.error('网络错误')
  }
  return Promise.reject(err)
})

export default api
