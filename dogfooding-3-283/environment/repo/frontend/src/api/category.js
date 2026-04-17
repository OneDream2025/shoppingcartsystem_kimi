import request from '@/utils/request'

export function getCategoryTree() {
  return request({
    url: '/category/tree',
    method: 'get'
  })
}

export function getCategoriesByLevel(level) {
  return request({
    url: `/category/level/${level}`,
    method: 'get'
  })
}

export function getSubCategories(parentId) {
  return request({
    url: `/category/children/${parentId}`,
    method: 'get'
  })
}
