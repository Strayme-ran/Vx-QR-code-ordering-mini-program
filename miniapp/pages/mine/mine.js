const app = getApp()
const { get } = require('../../utils/request')

Page({
  data: {
    userInfo: null,
    stats: {
      orderCount: 0,
      favoriteCount: 0
    }
  },

  onShow() {
    this.setData({
      userInfo: app.globalData.userInfo
    })

    this.loadStats()
  },

  loadStats() {
    const userId = app.globalData.userInfo && app.globalData.userInfo.id
    const tableNo = app.globalData.tableNo

    // 加载订单数量
    const orderRequest = userId
      ? get('/mini/order/list', { userId })
      : (tableNo ? get('/mini/order/listByTable', { shopId: app.globalData.shopId, tableNo }) : Promise.resolve([]))

    orderRequest.then(res => {
      this.setData({
        'stats.orderCount': (res || []).length
      })
    }).catch(() => {})

    // 加载收藏数量
    if (userId) {
      get('/mini/favorite/list', { userId }).then(res => {
        this.setData({
          'stats.favoriteCount': (res || []).length
        })
      }).catch(() => {})
    }
  },

  login() {
    wx.reLaunch({
      url: '/pages/login/login'
    })
  },

  logout() {
    wx.showModal({
      title: '提示',
      content: '确认退出登录？',
      success: (res) => {
        if (res.confirm) {
          app.clearUserInfo()
        }
      }
    })
  },

  goToOrders() {
    wx.switchTab({
      url: '/pages/order/order'
    })
  },

  goToFavorites() {
    if (!app.requireLogin()) return
    wx.navigateTo({
      url: '/pages/favorite/favorite'
    })
  },

  goToSettings() {
    if (!app.requireLogin()) return
    wx.navigateTo({
      url: '/pages/settings/settings'
    })
  },

  goToAbout() {
    if (!app.requireLogin()) return
    wx.navigateTo({
      url: '/pages/about/about'
    })
  }
})
