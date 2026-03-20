App({
  globalData: {
    baseUrl: 'http://localhost:617/api',
    shopId: 1,
    tableId: null,
    tableNo: null,
    userInfo: null,
    token: null,
    cart: [],
    loginRedirectUrl: null,
    autoEnterMenu: false
  },

  onLaunch(options) {
    this.checkLogin()
    this.loadCart()
    this.loadTableInfo()
    this.applyLaunchParams(options)
    this.checkLoginStatus()
  },

  checkLogin() {
    const userInfo = wx.getStorageSync('userInfo')
    if (userInfo) {
      this.globalData.userInfo = userInfo
    }
    const token = wx.getStorageSync('token')
    if (token) {
      this.globalData.token = token
    }
  },

  loadTableInfo() {
    const tableNo = wx.getStorageSync('tableNo')
    if (tableNo) {
      this.globalData.tableNo = tableNo
    }
    const shopId = wx.getStorageSync('shopId')
    if (shopId) {
      this.globalData.shopId = shopId
    }
  },

  applyLaunchParams(options) {
    const parsed = this.parseLaunchOptions(options)
    if (!parsed) return
    const { shopId, tableNo, autoEnterMenu } = parsed
    if (shopId) {
      this.globalData.shopId = shopId
      wx.setStorageSync('shopId', shopId)
    }
    if (tableNo) {
      this.globalData.tableNo = tableNo
      wx.setStorageSync('tableNo', tableNo)
    }
    if (autoEnterMenu) {
      this.globalData.autoEnterMenu = true
    }
  },

  parseLaunchOptions(options) {
    if (!options) return null
    const q = options.query || {}
    const qTableNo = q.tableNo || q.t
    const qShopId = q.shopId || q.s
    if (qTableNo) {
      return {
        tableNo: String(qTableNo),
        shopId: qShopId ? Number(qShopId) : null,
        autoEnterMenu: true
      }
    }
    if (options.scene) {
      const sceneStr = decodeURIComponent(String(options.scene))
      const m = this.parseQueryString(sceneStr)
      const sTableNo = m.tableNo || m.t
      const sShopId = m.shopId || m.s
      if (sTableNo) {
        return {
          tableNo: String(sTableNo),
          shopId: sShopId ? Number(sShopId) : null,
          autoEnterMenu: true
        }
      }
    }
    return null
  },

  parseQueryString(str) {
    const out = {}
    if (!str) return out
    const s = String(str).replace(/^\?/, '')
    s.split('&').forEach(pair => {
      if (!pair) return
      const idx = pair.indexOf('=')
      if (idx === -1) {
        const k = decodeURIComponent(pair)
        if (k) out[k] = ''
        return
      }
      const k = decodeURIComponent(pair.slice(0, idx))
      const v = decodeURIComponent(pair.slice(idx + 1))
      if (k) out[k] = v
    })
    return out
  },

  checkLoginStatus() {
    // 应用启动时不强制跳转登录页，让用户可以选择登录
    // 只有在需要登录功能时才检查
  },

  loadCart() {
    const cart = wx.getStorageSync('cart')
    if (cart) {
      this.globalData.cart = cart
    }
  },

  saveCart() {
    wx.setStorageSync('cart', this.globalData.cart)
  },

  setUserInfo(userInfo, token) {
    this.globalData.userInfo = userInfo
    wx.setStorageSync('userInfo', userInfo)
    if (token) {
      this.globalData.token = token
      wx.setStorageSync('token', token)
    }
    
    // 登录成功后跳转到之前记录的页面
    if (this.globalData.loginRedirectUrl) {
      const url = this.globalData.loginRedirectUrl
      this.globalData.loginRedirectUrl = null
      this.navigateToUrl(url)
    } else {
      // 没有记录的页面，跳转到首页
      wx.switchTab({
        url: '/pages/index/index'
      })
    }
  },

  navigateToUrl(url) {
    const u = String(url || '')
    const path = u.split('?')[0]
    const isTab = [
      '/pages/index/index',
      '/pages/menu/menu',
      '/pages/cart/cart',
      '/pages/order/order',
      '/pages/mine/mine'
    ].includes(path)
    if (isTab) {
      wx.switchTab({ url: path })
      return
    }
    wx.redirectTo({ url: u })
  },

  clearUserInfo() {
    this.globalData.userInfo = null
    this.globalData.token = null
    wx.removeStorageSync('userInfo')
    wx.removeStorageSync('token')
    this.globalData.loginRedirectUrl = null
    
    // 清除用户信息后跳转到登录页
    wx.reLaunch({
      url: '/pages/login/login'
    })
  },

  requireLogin(options = {}) {
    // 检查登录状态，未登录则跳转到登录页
    if (!this.globalData.userInfo) {
      // 记录当前页面信息，登录后跳回
      const pages = getCurrentPages()
      if (pages.length > 0) {
        const currentPage = pages[pages.length - 1]
        const route = currentPage.route
        const options = currentPage.options
        
        // 构建页面URL
        let url = `/${route}`
        if (options && Object.keys(options).length > 0) {
          const params = Object.keys(options).map(key => `${key}=${options[key]}`).join('&')
          url += `?${params}`
        }
        
        this.globalData.loginRedirectUrl = url
      }
      
      // 跳转到登录页
      wx.reLaunch({
        url: '/pages/login/login'
      })
      
      if (options.showToast !== false) {
        wx.showToast({
          title: '请先登录',
          icon: 'none',
          duration: 2000
        })
      }
      
      return false
    }
    return true
  },

  // 检查是否已登录（不跳转，只返回状态）
  isLoggedIn() {
    return !!this.globalData.userInfo
  }
})
