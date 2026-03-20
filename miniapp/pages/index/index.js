const app = getApp()
const { get } = require('../../utils/request')

Page({
  data: {
    tableNo: '',
    shopInfo: null,
    loading: false,
    tableList: ['A01', 'A02', 'A03', 'B01', 'B02'],
    selectedTable: null
  },

  onLoad(options) {
    if (!app.requireLogin()) {
      return
    }
  },

  onShow() {
    if (!app.requireLogin()) {
      return
    }
    this.loadShopInfo()
    if (app.globalData.autoEnterMenu && app.globalData.tableNo) {
      app.globalData.autoEnterMenu = false
      wx.switchTab({ url: '/pages/menu/menu' })
    }
  },

  loadShopInfo() {
    this.setData({
      loading: true
    })
    get('/mini/shop/info', { id: app.globalData.shopId }).then(res => {
      const shopInfo = {
        name: res?.name || '餐厅',
        address: res?.address || '暂无地址信息',
        phone: res?.phone || '暂无联系电话',
        businessHours: res?.businessHours || '暂无营业时间',
        status: typeof res?.status === 'number' ? res.status : 0
      }
      this.setData({
        shopInfo
      })
    }).catch(err => {
      console.error('加载店铺信息失败：', err)
    }).finally(() => {
      this.setData({
        loading: false
      })
    })
  },

  selectTable(e) {
    const tableNo = e.currentTarget.dataset.table
    this.setData({
      selectedTable: tableNo,
      tableNo: tableNo
    })
    app.globalData.tableNo = tableNo
    wx.setStorageSync('tableNo', tableNo)
    console.log('选择桌号：', tableNo)
  },

  goToMenu() {
    if (!this.data.selectedTable) {
      wx.showToast({
        title: '请先选择桌号',
        icon: 'none'
      })
      return
    }
    if (!this.data.shopInfo || this.data.shopInfo.status !== 1) {
      wx.showToast({
        title: '店铺已打烊',
        icon: 'none'
      })
      return
    }

    console.log('跳转到菜单页面，桌号：', this.data.selectedTable)
    wx.switchTab({
      url: '/pages/menu/menu'
    })
  }
})
