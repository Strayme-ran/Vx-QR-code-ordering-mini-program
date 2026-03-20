import request from '../utils/request'

export function getOrderList(params) {
  return request({
    url: '/admin/order/page',
    method: 'get',
    params
  })
}

export function getOrderDetail(orderId) {
  return request({
    url: '/admin/order/detail',
    method: 'get',
    params: { orderId }
  })
}

export function updateOrderStatus(orderId, status) {
  return request({
    url: '/admin/order/updateStatus',
    method: 'post',
    params: { orderId, status }
  })
}

export function completeOrder(data) {
  return request({
    url: '/admin/order/complete',
    method: 'post',
    data
  })
}
