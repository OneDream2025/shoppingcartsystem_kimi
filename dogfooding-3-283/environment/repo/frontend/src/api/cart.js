import request from '@/utils/request'

export function getCartList() {
  return request({
    url: '/cart/list',
    method: 'get'
  })
}

export function addToCart(data) {
  return request({
    url: '/cart/add',
    method: 'post',
    data
  })
}

export function updateCartItem(data) {
  return request({
    url: '/cart/update',
    method: 'put',
    data
  })
}

export function deleteCartItem(cartId) {
  return request({
    url: `/cart/delete/${cartId}`,
    method: 'delete'
  })
}

export function updateSelected(data) {
  return request({
    url: '/cart/select',
    method: 'put',
    data
  })
}

export function selectAll(selected) {
  return request({
    url: '/cart/selectAll',
    method: 'put',
    params: { selected }
  })
}
