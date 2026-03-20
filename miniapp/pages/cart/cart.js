const app = getApp()
const { post } = require('../../utils/request')

Page({
  data: {
    cart: [],
    totalAmount: 0,
    totalCount: 0,
    peopleCount: 1
  },

  onShow() {
    if (!app.requireLogin()) {
      return
    }
    this.loadCart()
  },

  loadCart() {
    const cart = (app.globalData.cart || []).map(item => ({
      ...item,
      quantity: item.quantity ? item.quantity : 1,
      cartKey: item.cartKey ? item.cartKey : String(item.id),
      specText: this.buildSpecText(item.specs)
    }))
    app.globalData.cart = cart
    app.saveCart()

    const totalAmount = cart.reduce((sum, item) => sum + Number(item.price) * item.quantity, 0)
    const totalCount = cart.reduce((sum, item) => sum + item.quantity, 0)
    
    this.setData({
      cart,
      totalAmount,
      totalCount
    })
  },

  buildSpecText(specs) {
    if (!specs) return ''
    try {
      const obj = typeof specs === 'string' ? JSON.parse(specs) : specs
      const required = obj.required ? String(obj.required) : ''
      const optional = Array.isArray(obj.optional) ? obj.optional.map(i => i && i.name).filter(Boolean) : []
      if (required && optional.length > 0) return `${required}，${optional.join('、')}`
      return required || (optional.length > 0 ? optional.join('、') : '')
    } catch (e) {
      return ''
    }
  },

  changeQuantity(e) {
    const { index, delta } = e.currentTarget.dataset
    const cart = [...this.data.cart]
    const item = cart[index]
    
    if (!item) return
    
    if (delta > 0) {
      const stock = item.stock || 999
      if (item.quantity >= stock) {
        wx.showToast({
          title: '已达库存上限',
          icon: 'none'
        })
        return
      }
      item.quantity += 1
    } else if (delta < 0) {
      if (item.quantity > 1) {
        item.quantity -= 1
      } else {
        cart.splice(index, 1)
      }
    }
    
    app.globalData.cart = cart
    app.saveCart()
    this.updateCartDisplay(cart)
  },

  onQuantityInput(e) {
    const { index } = e.currentTarget.dataset
    const value = e.detail.value
    const cart = [...this.data.cart]
    const item = cart[index]
    
    if (!item) return
    
    let quantity = parseInt(value) || 0
    
    if (quantity < 1) {
      quantity = 1
    }
    
    const stock = item.stock || 999
    if (quantity > stock) {
      quantity = stock
      wx.showToast({
        title: '已达库存上限',
        icon: 'none'
      })
    }
    
    if (quantity > 99) {
      quantity = 99
      wx.showToast({
        title: '最多 99 份',
        icon: 'none'
      })
    }
    
    item.quantity = quantity
    app.globalData.cart = cart
    app.saveCart()
    this.updateCartDisplay(cart)
  },

  updateCartDisplay(cart) {
    const totalAmount = cart.reduce((sum, item) => sum + item.price * item.quantity, 0)
    const totalCount = cart.reduce((sum, item) => sum + item.quantity, 0)
    this.setData({
      cart,
      totalAmount,
      totalCount
    })
  },

  changePeopleCount(e) {
    this.setData({
      peopleCount: parseInt(e.detail.value) || 1
    })
  },

  submitOrder() {
    if (this.data.cart.length === 0) {
      wx.showToast({
        title: '购物车为空',
        icon: 'none'
      })
      return
    }

    if (!app.globalData.tableNo) {
      wx.showToast({
        title: '请先选择桌号',
        icon: 'none'
      })
      setTimeout(() => {
        wx.switchTab({
          url: '/pages/index/index'
        })
      }, 1500)
      return
    }

    const order = {
      shopId: app.globalData.shopId,
      tableNo: app.globalData.tableNo,
      userId: app.globalData.userInfo?.id,
      peopleCount: this.data.peopleCount,
      totalAmount: this.data.totalAmount,
      status: 0,
      paymentStatus: 0,
      items: this.data.cart.map(item => ({
        dishId: item.id,
        dishName: item.name,
        dishPrice: item.price,
        quantity: item.quantity,
        specs: item.specs || ''
      }))
    }

    console.log('提交订单：', order)

    post('/mini/order/create', order).then(res => {
      console.log('下单成功，返回数据：', res)
      
      app.globalData.cart = []
      app.saveCart()
      
      wx.showToast({
        title: '下单成功',
        icon: 'success'
      })
      
      setTimeout(() => {
        const orderId = res.id
        console.log('跳转到支付页面，订单ID：', orderId)
        wx.navigateTo({
          url: '/pages/pay/pay?orderId=' + orderId
        })
      }, 1500)
    }).catch(err => {
      console.error('下单失败：', err)
      wx.showToast({
        title: '下单失败，请重试',
        icon: 'none'
      })
    })
  }
})
