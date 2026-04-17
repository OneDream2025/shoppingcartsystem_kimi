import request from '@/utils/request'

export function getAddressList() {
  return request({
    url: '/address/list',
    method: 'get'
  })
}

export function getAddressDetail(addressId) {
  return request({
    url: `/address/detail/${addressId}`,
    method: 'get'
  })
}

export function getDefaultAddress() {
  return request({
    url: '/address/default',
    method: 'get'
  })
}

export function addAddress(data) {
  return request({
    url: '/address/add',
    method: 'post',
    data
  })
}

export function updateAddress(data) {
  return request({
    url: '/address/update',
    method: 'put',
    data
  })
}

export function deleteAddress(addressId) {
  return request({
    url: `/address/delete/${addressId}`,
    method: 'delete'
  })
}

export function setDefaultAddress(addressId) {
  return request({
    url: `/address/setDefault/${addressId}`,
    method: 'put'
  })
}
