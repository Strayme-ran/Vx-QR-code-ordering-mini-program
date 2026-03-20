const app = getApp()
const { get, post } = require('../../utils/request')

Page({
  data: {
    categories: [],
    dishes: [],
    currentCategory: 0,
    loading: false,
    cart: [],
    currentDishes: [],
    cartCount: 0,
    cartTotal: '0.00',
    specDialogVisible: false,
    specDish: null,
    selectedRequiredIndex: 0,
    selectedOptionalIndexSet: {}
  },

  onLoad(options) {
    if (options) {
      app.applyLaunchParams({ query: options, scene: options.scene })
    }
  },

  normalizeId(value) {
    if (value === null || value === undefined) return ''
    return String(value)
  },

  normalizeDish(dish) {
    if (!dish) return dish
    const categoryId = dish.categoryId !== undefined ? dish.categoryId : dish.category_id
    const sortOrder = dish.sortOrder !== undefined ? dish.sortOrder : dish.sort_order
    const salesCount = dish.salesCount !== undefined ? dish.salesCount : dish.sales_count
    const specsObj = this.parseSpecs(dish.specs)
    return {
      ...dish,
      categoryId,
      sortOrder,
      salesCount,
      specsObj
    }
  },

  normalizeCategory(category) {
    if (!category) return category
    const sortOrder = category.sortOrder !== undefined ? category.sortOrder : category.sort_order
    return {
      ...category,
      sortOrder
    }
  },

  parseSpecs(specs) {
    if (!specs) return null
    try {
      if (typeof specs === 'string') return JSON.parse(specs)
      return specs
    } catch (e) {
      return null
    }
  },

  onShow() {
    // 检查登录状态
    if (!app.requireLogin()) {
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

    if (!app.globalData.cart) {
      app.globalData.cart = []
    }

    const normalizedCart = (app.globalData.cart || []).map(item => ({
      ...item,
      quantity: item.quantity ? item.quantity : 1
    }))
    app.globalData.cart = normalizedCart
    app.saveCart()

    this.setData({
      cart: normalizedCart,
      cartCount: this.getCartCount(),
      cartTotal: this.getCartTotal()
    })
    this.loadMenu()
  },

  loadMenu() {
    this.setData({ loading: true })
    get('/mini/dish/list', { shopId: app.globalData.shopId }).then(res => {
      const categories = (res && res.categories ? res.categories : []).map(c => this.normalizeCategory(c))
      const dishes = (res && res.dishes ? res.dishes : []).map(d => this.normalizeDish(d))
      this.setData({
        categories,
        dishes,
        loading: false
      })

      if (this.data.currentCategory >= categories.length) {
        this.setData({ currentCategory: 0 })
      }

      this.syncFavorites().then(() => {
        this.updateCurrentDishes()
      })

      if ((!categories || categories.length === 0) && (!dishes || dishes.length === 0)) {
        wx.showToast({
          title: '暂无菜品数据',
          icon: 'none'
        })
      }
    }).catch(err => {
      console.error('加载菜单失败：', err)
      this.setData({ loading: false })
      wx.showToast({
        title: '加载失败，请检查网络',
        icon: 'none'
      })
    })
  },

  syncFavorites() {
    const userId = app.globalData.userInfo && app.globalData.userInfo.id
    if (!userId) {
      const dishes = (this.data.dishes || []).map(d => ({ ...d, isFavorited: false }))
      this.setData({ dishes })
      return Promise.resolve()
    }

    return get('/mini/favorite/list', { userId }).then(res => {
      const favorites = res || []
      const favoritedDishIdSet = new Set(favorites.map(f => String(f.dishId)))
      const dishes = (this.data.dishes || []).map(d => ({
        ...d,
        isFavorited: favoritedDishIdSet.has(String(d.id))
      }))
      this.setData({ dishes })
    }).catch(() => {})
  },

  updateCurrentDishes() {
    const categories = this.data.categories || []
    const dishes = this.data.dishes || []

    if (categories.length === 0) {
      this.setData({ currentDishes: dishes })
      return
    }

    const currentCategory = categories[this.data.currentCategory]
    if (!currentCategory) {
      this.setData({ currentDishes: [] })
      return
    }

    const currentCategoryId = this.normalizeId(currentCategory.id)
    const filteredDishes = dishes.filter(dish =>
      this.normalizeId(dish.categoryId) === currentCategoryId
    )

    this.setData({ currentDishes: filteredDishes })
  },

  switchCategory(e) {
    const index = e.currentTarget.dataset.index
    this.setData({
      currentCategory: index
    })
    this.updateCurrentDishes()
  },

  addToCart(e) {
    const dish = e.currentTarget.dataset.dish
    if (!dish || !dish.id) return
    if (dish.specsObj && dish.specsObj.requiredOptions && dish.specsObj.requiredOptions.length > 0) {
      this.openSpecDialog(dish)
      return
    }

    const cart = app.globalData.cart || []
    const cartKey = String(dish.id)
    const existingIndex = cart.findIndex(item => item.cartKey === cartKey)

    if (existingIndex >= 0) {
      cart[existingIndex].quantity = (cart[existingIndex].quantity || 1) + 1
    } else {
      cart.push({
        cartKey,
        id: dish.id,
        name: dish.name,
        price: Number(dish.price),
        image: dish.image,
        stock: dish.stock || 999,
        quantity: 1,
        specs: ''
      })
    }

    app.globalData.cart = cart
    app.saveCart()
    
    this.setData({
      cart: cart,
      cartCount: this.getCartCount(),
      cartTotal: this.getCartTotal()
    })
    
    wx.showToast({
      title: '已加入购物车',
      icon: 'success'
    })
  },

  openSpecDialog(dish) {
    this.setData({
      specDialogVisible: true,
      specDish: dish,
      selectedRequiredIndex: 0,
      selectedOptionalIndexSet: {}
    })
  },

  closeSpecDialog() {
    this.setData({
      specDialogVisible: false,
      specDish: null,
      selectedRequiredIndex: 0,
      selectedOptionalIndexSet: {}
    })
  },

  selectRequiredOption(e) {
    const index = e.currentTarget.dataset.index
    this.setData({ selectedRequiredIndex: index })
  },

  toggleOptionalOption(e) {
    const index = e.currentTarget.dataset.index
    const set = { ...(this.data.selectedOptionalIndexSet || {}) }
    set[index] = !set[index]
    this.setData({ selectedOptionalIndexSet: set })
  },

  confirmSpecAdd() {
    const dish = this.data.specDish
    const specsObj = dish && dish.specsObj
    if (!dish || !specsObj) return

    const mode = specsObj.mode || 'base_plus'
    const requiredOptions = specsObj.requiredOptions || []
    const optionalOptions = specsObj.optionalOptions || []
    const required = requiredOptions[this.data.selectedRequiredIndex]
    if (!required) {
      wx.showToast({ title: '请选择规格', icon: 'none' })
      return
    }

    const selectedOptional = []
    const selectedSet = this.data.selectedOptionalIndexSet || {}
    Object.keys(selectedSet).forEach(k => {
      if (selectedSet[k]) {
        const opt = optionalOptions[Number(k)]
        if (opt) selectedOptional.push(opt)
      }
    })

    let unitPrice = 0
    if (mode === 'independent') {
      unitPrice = Number(required.price || 0)
    } else {
      unitPrice = Number(dish.price || 0) + Number(required.delta || 0)
    }
    unitPrice += selectedOptional.reduce((sum, o) => sum + Number(o.delta || 0), 0)

    const specText = required.name
    const attrText = selectedOptional.map(o => o.name).join('、')
    const specsPayload = {
      mode,
      required: specText,
      optional: selectedOptional.map(o => ({ name: o.name, delta: Number(o.delta || 0) }))
    }
    const specsStr = JSON.stringify(specsPayload)

    const cartKey = `${dish.id}|${specText}|${selectedOptional.map(o => o.name).join(',')}`
    const cart = app.globalData.cart || []
    const existingIndex = cart.findIndex(item => item.cartKey === cartKey)

    if (existingIndex >= 0) {
      cart[existingIndex].quantity = (cart[existingIndex].quantity || 1) + 1
    } else {
      cart.push({
        cartKey,
        id: dish.id,
        name: dish.name,
        price: unitPrice,
        image: dish.image,
        stock: dish.stock || 999,
        quantity: 1,
        specs: specsStr
      })
    }

    app.globalData.cart = cart
    app.saveCart()
    this.setData({
      cart,
      cartCount: this.getCartCount(),
      cartTotal: this.getCartTotal()
    })
    this.closeSpecDialog()
    wx.showToast({ title: '已加入购物车', icon: 'success' })
  },

  toggleFavorite(e) {
    if (!app.requireLogin()) return
    const dish = e.currentTarget.dataset.dish
    const userId = app.globalData.userInfo && app.globalData.userInfo.id
    if (!dish || !dish.id) return
    if (!userId) {
      wx.showToast({
        title: '登录信息异常，请重新登录',
        icon: 'none'
      })
      return
    }

    const isFavorited = !!dish.isFavorited
    const api = isFavorited ? '/mini/favorite/delete' : '/mini/favorite/add'
    const payload = { userId, dishId: dish.id }

    post(api, payload).then(() => {
      const dishes = (this.data.dishes || []).map(d => {
        if (d.id === dish.id) {
          return { ...d, isFavorited: !isFavorited }
        }
        return d
      })
      this.setData({ dishes })
      this.updateCurrentDishes()
      wx.showToast({
        title: isFavorited ? '已取消收藏' : '已收藏',
        icon: 'success'
      })
    }).catch(() => {})
  },

  getCartTotal() {
    const cart = this.data.cart || []
    const total = cart.reduce((sum, item) => {
      return sum + (parseFloat(item.price) * item.quantity)
    }, 0)
    return total.toFixed(2)
  },

  getCartCount() {
    const cart = this.data.cart || []
    return cart.reduce((total, item) => {
      return total + item.quantity
    }, 0)
  },

  goToCart() {
    wx.switchTab({
      url: '/pages/cart/cart'
    })
  }
})
