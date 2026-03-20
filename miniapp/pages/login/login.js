const app = getApp()
const { post } = require('../../utils/request')

Page({
  data: {
    loading: false,
    userInfo: null
  },

  onLoad() {
    // 检查是否已登录
    if (app.globalData.userInfo) {
      this.setData({
        userInfo: app.globalData.userInfo
      })
    }
  },

  handleGetUserProfile() {
    if (this.data.loading) return

    wx.getUserProfile({
      desc: '用于完善用户资料',
      success: (res) => {
        const userInfo = res.userInfo
        this.doLogin(userInfo)
      },
      fail: (err) => {
        console.error('获取用户信息失败：', err)
        wx.showToast({
          title: '登录失败',
          icon: 'none'
        })
      }
    })
  },

  doLogin(userInfo) {
    this.setData({ loading: true })

    let openid = wx.getStorageSync('openid')
    if (!openid) {
      openid = `openid_${Date.now()}_${Math.random().toString(16).slice(2)}`
      wx.setStorageSync('openid', openid)
    }
    app.globalData.openid = openid

    post('/mini/user/login', {
      openid,
      nickname: userInfo.nickName,
      avatar: userInfo.avatarUrl
    }).then(res => {
      const serverUser = res && res.user ? res.user : null
      const userData = {
        ...userInfo,
        id: serverUser ? serverUser.id : null,
        openid: serverUser ? serverUser.openid : openid
      }

      app.setUserInfo(userData, res ? res.token : null)

      this.setData({
        userInfo: userData
      })

      wx.showToast({
        title: '登录成功',
        icon: 'success'
      })
    }).catch((err) => {
      console.error('登录失败：', err)
      wx.showToast({
        title: '登录失败，请重试',
        icon: 'none'
      })
    }).finally(() => {
      this.setData({ loading: false })
    })
  },

  logout() {
    wx.showModal({
      title: '提示',
      content: '确认退出登录？',
      success: (res) => {
        if (res.confirm) {
          app.clearUserInfo()
          
          // 更新页面显示
          this.setData({
            userInfo: null
          })
        }
      }
    })
  },

  // 暂时跳过登录（仅开发环境使用）
  skipLogin() {
    // 仅开发环境可用
    if (process.env.NODE_ENV === 'development') {
      const mockUserInfo = {
        nickName: '测试用户',
        avatarUrl: '/images/default-avatar.png',
        gender: 0,
        country: '中国',
        province: '北京',
        city: '北京'
      }
      this.doLogin(mockUserInfo)
    }
  }
})
