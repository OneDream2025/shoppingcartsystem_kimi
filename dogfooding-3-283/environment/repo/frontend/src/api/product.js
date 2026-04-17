import request from '@/utils/request'

export function getProductList(params) {
  return request({
    url: '/product/list',
    method: 'get',
    params
  })
}

export function getProductDetail(id) {
  return request({
    url: `/product/detail/${id}`,
    method: 'get'
  })
}

export function getProductsByCategory(categoryId, params) {
  return request({
    url: `/product/category/${categoryId}`,
    method: 'get',
    params
  })
}
