function request(url, method, data) {
  const app = getApp()
  const baseUrl = app.globalData.baseUrl || 'http://localhost:617/api'
  const token = app.globalData.token || wx.getStorageSync('token')
  const header = {
    'content-type': 'application/json'
  }
  if (token) {
    header.Authorization = `Bearer ${token}`
  }
  
  return new Promise((resolve, reject) => {
    wx.request({
      url: baseUrl + url,
      method: method,
      data: data,
      header,
      success(res) {
        if (res.data.code === 1) {
          resolve(res.data.data)
        } else {
          wx.showToast({
            title: res.data.msg || '请求失败',
            icon: 'none'
          })
          reject(res.data)
        }
      },
      fail(err) {
        wx.showToast({
          title: '网络错误',
          icon: 'none'
        })
        reject(err)
      }
    })
  })
}

function get(url, data) {
  return request(url, 'GET', data)
}

function post(url, data) {
  return request(url, 'POST', data)
}

module.exports = {
  get,
  post
}
