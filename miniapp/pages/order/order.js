const app = getApp()
const { get } = require('../../utils/request')

Page({
  data: {
    orders: [],
    pendingOrders: [],
    otherOrders: [],
    loading: false
  },

  onShow() {
    if (!app.requireLogin()) {
      return
    }
    this.loadOrders()
  },

  loadOrders() {
    this.setData({ loading: true })
    const userId = app.globalData.userInfo && app.globalData.userInfo.id

    const request = userId
      ? get('/mini/order/list', { userId })
      : get('/mini/order/listByTable', { shopId: app.globalData.shopId, tableNo: app.globalData.tableNo })

    request.then(res => {
      const orders = res || []
      const pendingOrders = orders.filter(o => o.status === 2 && o.paymentStatus === 1)
      const otherOrders = orders.filter(o => !(o.status === 2 && o.paymentStatus === 1))
      this.setData({
        orders,
        pendingOrders,
        otherOrders,
        loading: false
      })
    }).catch(() => {
      this.setData({ loading: false })
    })
  },

  goToDetail(e) {
    const orderId = e.currentTarget.dataset.id
    wx.navigateTo({
      url: `/pages/order/detail/detail?id=${orderId}`
    })
  },

  getStatusText(status) {
    const statusMap = {
      0: '待确认',
      1: '制作中',
      2: '已出餐',
      3: '已完成',
      4: '已取消'
    }
    return statusMap[status] || '未知'
  }
})
