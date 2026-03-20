const app = getApp()

Page({
  data: {
    shopId: '',
    tableNo: ''
  },

  onShow() {
    this.setData({
      shopId: app.globalData.shopId,
      tableNo: app.globalData.tableNo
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
  }
})
