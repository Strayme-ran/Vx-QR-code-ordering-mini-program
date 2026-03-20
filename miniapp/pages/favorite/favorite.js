const app = getApp()
const { get, post } = require('../../utils/request')

Page({
  data: {
    favorites: [],
    loading: false
  },

  onLoad() {
    this.loadFavorites()
  },

  onShow() {
    this.loadFavorites()
  },

  loadFavorites() {
    const userId = app.globalData.userInfo && app.globalData.userInfo.id
    if (!userId) {
      this.setData({ favorites: [] })
      return
    }

    this.setData({ loading: true })
    get('/mini/favorite/list', { userId }).then(res => {
      this.setData({
        favorites: res || [],
        loading: false
      })
    }).catch(() => {
      this.setData({ loading: false })
    })
  },

  removeFavorite(e) {
    const dishId = e.currentTarget.dataset.dishId
    wx.showModal({
      title: '提示',
      content: '确认取消收藏？',
      success: (res) => {
        if (res.confirm) {
          this.doRemoveFavorite(dishId)
        }
      }
    })
  },

  doRemoveFavorite(dishId) {
    const userId = app.globalData.userInfo && app.globalData.userInfo.id
    if (!userId || !dishId) {
      wx.showToast({
        title: '参数错误',
        icon: 'none'
      })
      return
    }

    wx.showLoading({ title: '取消中' })
    post('/mini/favorite/delete', { userId, dishId }).then(() => {
      wx.hideLoading()
      wx.showToast({
        title: '已取消收藏',
        icon: 'success'
      })
      this.loadFavorites()
    }).catch(() => {
      wx.hideLoading()
      wx.showToast({
        title: '取消失败',
        icon: 'none'
      })
    })
  }
})
