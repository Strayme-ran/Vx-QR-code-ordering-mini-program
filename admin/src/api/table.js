import request from '../utils/request'

export function getTableList(params) {
  return request({
    url: '/admin/table/list',
    method: 'get',
    params
  })
}

export function saveTable(data) {
  return request({
    url: '/admin/table/save',
    method: 'post',
    data
  })
}

export function deleteTable(id) {
  return request({
    url: '/admin/table/delete',
    method: 'post',
    params: { id }
  })
}

export function getTableQrcode(id) {
  return request({
    url: '/admin/table/qrcode',
    method: 'get',
    params: { id }
  })
}
