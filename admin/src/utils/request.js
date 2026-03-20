import axios from 'axios'
import { Message } from 'element-ui'

const request = axios.create({
  baseURL: process.env.VUE_APP_API_BASE_URL || '/api',
  timeout: 5000
})

request.interceptors.request.use(config => {
  const token = localStorage.getItem('token')
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

request.interceptors.response.use(
  response => {
    const res = response.data
    if (res.code === 1) {
      return res.data
    } else {
      if (res.code === 401) {
        localStorage.removeItem('token')
        if (window.location.hash !== '#/login') {
          window.location.hash = '#/login'
        }
      }
      Message.error(res.msg || '请求失败')
      return Promise.reject(new Error(res.msg || '请求失败'))
    }
  },
  error => {
    const msg = error && error.response && error.response.data && error.response.data.msg
    Message.error(msg || '网络错误')
    return Promise.reject(error)
  }
)

export default request
