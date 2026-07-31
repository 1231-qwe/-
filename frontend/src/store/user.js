import { defineStore } from 'pinia'
import { login as loginApi, getUserInfo as getUserInfoApi, logout as logoutApi } from '../api/auth'

const defaultUserInfo = () => ({
  userId: null,
  username: '',
  realName: '',
  roleId: null,
  roleCode: '',
  roleName: ''
})

export const useUserStore = defineStore('user', {
  state: () => ({
    // 纯内存存储，刷新页面后自动丢失，强制重新登录
    token: '',
    userInfo: defaultUserInfo()
  }),
  getters: {
    // 是否管理员
    isAdmin: (state) => state.userInfo.roleCode === 'ADMIN',
    // 是否市场部
    isMarket: (state) => state.userInfo.roleCode === 'MARKET',
    // 是否查看员
    isViewer: (state) => state.userInfo.roleCode === 'VIEWER',
    // 是否可编辑（ADMIN + MARKET）
    canEdit: (state) => ['ADMIN', 'MARKET'].includes(state.userInfo.roleCode),
    // 是否已登录
    isLogin: (state) => !!state.token
  },
  actions: {
    // 登录
    async login(loginForm) {
      const res = await loginApi(loginForm)
      const data = res.data || res
      this.token = data.token
      // 后端 LoginVO 将用户信息字段与 token 平级返回，需手动提取
      const userInfo = data.userInfo || {
        userId: data.userId,
        username: data.username,
        realName: data.realName,
        roleId: data.roleId,
        roleCode: data.roleCode,
        roleName: data.roleName
      }
      this.setUserInfo(userInfo)
      return data
    },
    // 获取用户信息
    async getUserInfo() {
      const res = await getUserInfoApi()
      const data = res.data || res
      this.setUserInfo(data)
      return data
    },
    // 设置用户信息
    setUserInfo(info) {
      this.userInfo = { ...defaultUserInfo(), ...info }
    },
    // 退出登录
    async logout() {
      // 先通知后端使 token 失效（即使失败也执行本地清理）
      try {
        if (this.token) {
          await logoutApi()
        }
      } catch (e) {
        // 忽略后端登出失败
      } finally {
        this.token = ''
        this.userInfo = defaultUserInfo()
        // 使用 window.location 避免与 router 模块的循环依赖
        window.location.href = '/login'
      }
    }
  }
})
