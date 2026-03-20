import request from '../utils/request'

export function getDishList(params) {
  return request({
    url: '/admin/dish/page',
    method: 'get',
    params
  })
}

export function saveDish(data) {
  return request({
    url: '/admin/dish/save',
    method: 'post',
    data
  })
}

export function deleteDish(id) {
  return request({
    url: '/admin/dish/delete',
    method: 'post',
    params: { id }
  })
}