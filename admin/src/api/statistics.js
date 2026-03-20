import request from '../utils/request'

export function getTodayStatistics(shopId) {
  return request({
    url: '/admin/statistics/today',
    method: 'get',
    params: { shopId }
  })
}

export function getRecentOrders(shopId, limit) {
  return request({
    url: '/admin/statistics/recent',
    method: 'get',
    params: { shopId, limit }
  })
}