const app = getApp()
const { get, post } = require('../../utils/request')

Page({
  data: {
    orderId: null,
    orderNo: '',
    totalAmount: 0,
    tableNo: '',
    peopleCount: 1,
    payToken: null,
    loading: false
  },

  onLoad(options) {
    if (!app.requireLogin()) {
      return
    }
    const { orderId } = options
    if (orderId) {
      this.loadOrderDetail(orderId)
    }
  },

  loadOrderDetail(orderId) {
    this.setData({ loading: true })
    get('/mini/order/detail', { orderId }).then(res => {
      this.setData({
        orderId: res.order.id,
        orderNo: res.order.orderNo,
        totalAmount: res.order.totalAmount,
        tableNo: res.order.tableNo,
        peopleCount: res.order.peopleCount,
        loading: false
      })
    }).catch(() => {
      this.setData({ loading: false })
    })
  },

  payWithWeChat() {
    if (this.data.loading) return

    this.setData({ loading: true })
    
    wx.showLoading({
      title: '支付中...'
    })

    post('/mini/payment/wechat', {
      orderId: this.data.orderId
    }).then(res => {
      const paymentParams = res && res.paymentParams ? res.paymentParams : {}
      this.setData({ payToken: res ? res.payToken : null })
      wx.requestPayment({
        timeStamp: paymentParams.timeStamp,
        nonceStr: paymentParams.nonceStr,
        package: paymentParams.package,
        signType: paymentParams.signType,
        paySign: paymentParams.paySign,
        success: () => {
          wx.hideLoading()
          this.completePayment(0)
        },
        fail: (err) => {
          wx.hideLoading()
          wx.showToast({
            title: '支付失败',
            icon: 'none'
          })
          this.setData({ loading: false })

          wx.showModal({
            title: '提示',
            content: '开发环境微信支付参数可能无效，是否模拟支付成功？',
            success: (r) => {
              if (r.confirm) {
                this.completePayment(0)
              }
            }
          })
        }
      })
    }).catch(err => {
      wx.hideLoading()
      wx.showToast({
        title: '支付失败',
        icon: 'none'
      })
      this.setData({ loading: false })
    })
  },

  payWithCash() {
    wx.showModal({
      title: '提示',
      content: '确认使用现金支付？',
      success: (res) => {
        if (res.confirm) {
          this.setData({ loading: true })
          post('/mini/payment/wechat', {
            orderId: this.data.orderId
          }).then(r => {
            this.setData({ payToken: r ? r.payToken : null })
            this.setData({ loading: false })
            this.completePayment(1)
          }).catch(() => {
            this.setData({ loading: false })
            wx.showToast({
              title: '支付失败',
              icon: 'none'
            })
          })
        }
      }
    })
  },

  completePayment(paymentType) {
    if (this.data.loading) return

    this.setData({ loading: true })
    
    post('/mini/payment/complete', {
      orderId: this.data.orderId,
      paymentType: paymentType,
      payToken: this.data.payToken
    }).then(res => {
      wx.showToast({
        title: '支付成功',
        icon: 'success'
      })
      setTimeout(() => {
        wx.switchTab({
          url: '/pages/order/order'
        })
      }, 1500)
    }).catch(() => {
      wx.showToast({
        title: '支付失败',
        icon: 'none'
      })
      this.setData({ loading: false })
    })
  },

  cancelOrder() {
    wx.showModal({
      title: '提示',
      content: '确认取消订单？',
      success: (res) => {
        if (res.confirm) {
          post('/mini/order/cancel', {
            orderId: this.data.orderId
          }).then(res => {
            wx.showToast({
              title: '订单已取消',
              icon: 'success'
            })
            setTimeout(() => {
              wx.switchTab({
                url: '/pages/order/order'
              })
            }, 1500)
          }).catch(() => {
            wx.showToast({
              title: '取消失败',
              icon: 'none'
            })
          })
        }
      }
    })
  }
})
