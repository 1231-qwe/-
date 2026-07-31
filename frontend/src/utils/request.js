import axios from 'axios'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useUserStore } from '../store/user'

// 创建 axios 实例
const service = axios.create({
  baseURL: '/api',
  timeout: 30000
})

// 是否正在刷新/跳转登录，避免重复弹窗
let isRedirecting = false

// 请求拦截器
service.interceptors.request.use(
  (config) => {
    // 添加 Authorization header（从 Pinia store 获取）
    const userStore = useUserStore()
    if (userStore.token) {
      config.headers['Authorization'] = `Bearer ${userStore.token}`
    }
    return config
  },
  (error) => {
    return Promise.reject(error)
  }
)

// 响应拦截器
service.interceptors.response.use(
  (response) => {
    const res = response.data

    // blob 类型直接返回（文件下载）
    if (response.config.responseType === 'blob') {
      return res
    }

    // 约定后端返回结构 { code, message, data }
    // code 为 200/0 表示成功
    if (res.code !== undefined && res.code !== 200 && res.code !== 0) {
      // 401: token 过期
      if (res.code === 401) {
        handleUnauthorized()
        return Promise.reject(new Error(res.message || '登录已过期'))
      }
      // 403: 无权限
      if (res.code === 403) {
        ElMessage.error(res.message || '没有权限访问')
        return Promise.reject(new Error(res.message || '没有权限访问'))
      }
      ElMessage.error(res.message || '请求失败')
      return Promise.reject(new Error(res.message || '请求失败'))
    }
    return res
  },
  (error) => {
    const { response } = error
    if (response) {
      switch (response.status) {
        case 401:
          handleUnauthorized()
          break
        case 403:
          ElMessage.error('没有权限访问该资源')
          break
        case 404:
          ElMessage.error('请求资源不存在')
          break
        case 500:
          ElMessage.error(response.data?.message || '服务器内部错误')
          break
        default:
          ElMessage.error(response.data?.message || `请求失败(${response.status})`)
      }
    } else if (error.code === 'ECONNABORTED') {
      ElMessage.error('请求超时，请稍后重试')
    } else {
      ElMessage.error('网络异常，请检查网络连接')
    }
    return Promise.reject(error)
  }
)

// 处理 401 未授权：跳转登录
function handleUnauthorized() {
  if (isRedirecting) return
  isRedirecting = true
  ElMessageBox.confirm('登录状态已过期，请重新登录', '提示', {
    confirmButtonText: '重新登录',
    cancelButtonText: '取消',
    type: 'warning'
  })
    .then(() => {
      window.location.href = '/login'
    })
    .catch(() => {
      window.location.href = '/login'
    })
    .finally(() => {
      isRedirecting = false
    })
}

export default service
