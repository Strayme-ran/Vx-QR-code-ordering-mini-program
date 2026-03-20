import request from '../utils/request'

export function getCategoryList(params) {
  return request({
    url: '/admin/category/list',
    method: 'get',
    params
  })
}

export function saveCategory(data) {
  return request({
    url: '/admin/category/save',
    method: 'post',
    data
  })
}

export function deleteCategory(id) {
  return request({
    url: '/admin/category/delete',
    method: 'post',
    params: { id }
  })
}