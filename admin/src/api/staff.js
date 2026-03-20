import request from '../utils/request'

export function listStaff(params) {
  return request({
    url: '/admin/staff/list',
    method: 'get',
    params
  })
}

export function saveStaff(data) {
  return request({
    url: '/admin/staff/save',
    method: 'post',
    data
  })
}

export function deleteStaff(id) {
  return request({
    url: '/admin/staff/delete',
    method: 'post',
    params: { id }
  })
}
