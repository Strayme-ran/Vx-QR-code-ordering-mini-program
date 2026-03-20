const app = getApp()
const { get } = require('../../../utils/request')

Page({
  data: {
    orderId: null,
    order: null,
    items: [],
    loading: false
  },

  onLoad(options) {
    const { id } = options
    if (id) {
      this.setData({ orderId: id })
      this.loadOrderDetail(id)
    }
  },

  loadOrderDetail(orderId) {
    this.setData({ loading: true })
    get('/mini/order/detail', { orderId }).then(res => {
      this.setData({
        order: res.order,
        items: res.items,
        loading: false
      })
    }).catch(() => {
      this.setData({ loading: false })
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
  },

  getPaymentStatusText(paymentStatus) {
    const statusMap = {
      0: '未支付',
      1: '已支付'
    }
    return statusMap[paymentStatus] || '未知'
  },

  cancelOrder() {
    if (this.data.order.status !== 0) {
      wx.showToast({
        title: '订单已确认，无法取消',
        icon: 'none'
      })
      return
    }

    wx.showModal({
      title: '提示',
      content: '确认取消订单？',
      success: (res) => {
        if (res.confirm) {
          this.doCancelOrder()
        }
      }
    })
  },

  doCancelOrder() {
    const { post } = require('../../../utils/request')
    post('/mini/order/cancel', {
      orderId: this.data.orderId
    }).then(res => {
      wx.showToast({
        title: '订单已取消',
        icon: 'success'
      })
      setTimeout(() => {
        wx.navigateBack()
      }, 1500)
    }).catch(() => {
      wx.showToast({
        title: '取消失败',
        icon: 'none'
      })
    })
  },

  deleteOrder() {
    wx.showModal({
      title: '提示',
      content: '确认删除该订单？删除后无法恢复',
      success: (res) => {
        if (res.confirm) {
          this.doDeleteOrder()
        }
      }
    })
  },

  doDeleteOrder() {
    const { post } = require('../../../utils/request')
    wx.showLoading({ title: '删除中' })
    post('/mini/order/delete', { orderId: this.data.orderId }).then(() => {
      wx.hideLoading()
      wx.showToast({
        title: '删除成功',
        icon: 'success'
      })
      setTimeout(() => {
        wx.switchTab({
          url: '/pages/order/order'
        })
      }, 1500)
    }).catch(() => {
      wx.hideLoading()
      wx.showToast({
        title: '删除失败',
        icon: 'none'
      })
    })
  },

  payOrder() {
    if (this.data.order.paymentStatus === 1) {
      wx.showToast({
        title: '订单已支付',
        icon: 'none'
      })
      return
    }

    wx.navigateTo({
      url: `/pages/pay/pay?orderId=${this.data.orderId}`
    })
  },

  onPullDownRefresh() {
    this.loadOrderDetail(this.data.orderId)
    setTimeout(() => {
      wx.stopPullDownRefresh()
    }, 1000)
  },

  onRemarkInput(e) {
    const remark = e.detail.value
    this.setData({
      'order.remark': remark
    })
  },

  saveRemark() {
    const { post } = require('../../../utils/request')
    const remark = this.data.order.remark || ''
    
    wx.showLoading({ title: '保存中' })
    post('/mini/order/updateRemark', {
      id: this.data.orderId,
      remark: remark
    }).then(() => {
      wx.hideLoading()
      wx.showToast({
        title: '备注已保存',
        icon: 'success'
      })
    }).catch(() => {
      wx.hideLoading()
      wx.showToast({
        title: '保存失败',
        icon: 'none'
      })
    })
  },

  urgeOrder() {
    const { post } = require('../../../utils/request')
    
    wx.showModal({
      title: '催单',
      content: '确认催单？商家会尽快处理您的订单',
      success: (res) => {
        if (res.confirm) {
          wx.showLoading({ title: '催单中' })
          post('/mini/order/urge', {
            id: this.data.orderId
          }).then(() => {
            wx.hideLoading()
            wx.showToast({
              title: '催单成功',
              icon: 'success'
            })
          }).catch(() => {
            wx.hideLoading()
            wx.showToast({
              title: '催单失败',
              icon: 'none'
            })
          })
        }
      }
    })
  }
})