import axios from 'axios'

const http = axios.create({ baseURL: '/api', timeout: 10000 })
http.interceptors.request.use((config) => {
  const token = localStorage.getItem('mall_token')
  if (token) config.headers.Authorization = `Bearer ${token}`
  return config
})
http.interceptors.response.use((response) => {
  if (response.data?.code !== undefined && response.data.code !== 0) {
    return Promise.reject({ response, message: response.data.message || '请求失败' })
  }
  return response
}, (error) => {
  if (error.response?.status === 401) localStorage.removeItem('mall_token')
  return Promise.reject(error)
})
export default http