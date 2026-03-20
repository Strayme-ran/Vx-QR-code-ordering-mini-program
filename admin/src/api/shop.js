import request from '../utils/request'

export function getShopInfo(id) {
  return request({
    url: '/admin/shop/info',
    method: 'get',
    params: { id }
  })
}

export function saveShop(data) {
  return request({
    url: '/admin/shop/save',
    method: 'post',
    data
  })
}