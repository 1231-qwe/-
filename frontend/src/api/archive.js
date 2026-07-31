import request from '../utils/request'

// 分页查询档案
export function getArchivePage(params) {
  return request({
    url: '/archive/page',
    method: 'get',
    params
  })
}

// 根据ID获取档案详情
export function getArchiveById(id) {
  return request({
    url: `/archive/${id}`,
    method: 'get'
  })
}

// 新增档案
export function createArchive(data) {
  return request({
    url: '/archive',
    method: 'post',
    data
  })
}

// 修改档案
export function updateArchive(data) {
  return request({
    url: '/archive',
    method: 'put',
    data
  })
}

// 删除档案
export function deleteArchive(id) {
  return request({
    url: `/archive/${id}`,
    method: 'delete'
  })
}

// 批量导入档案
export function importArchives(formData) {
  return request({
    url: '/archive/import',
    method: 'post',
    data: formData,
    headers: { 'Content-Type': 'multipart/form-data' }
  })
}

// 导出档案
export function exportArchives(params, ids) {
  const query = { ...params }
  if (ids && ids.length) {
    query.ids = ids.join(',')
  }
  return request({
    url: '/archive/export',
    method: 'get',
    params: query,
    responseType: 'blob'
  })
}

// 下载导入模板
export function downloadTemplate() {
  return request({
    url: '/archive/template',
    method: 'get',
    responseType: 'blob'
  })
}

// 重复校验（型号 + 项目）
export function checkDuplicate(params) {
  return request({
    url: '/archive/check-duplicate',
    method: 'get',
    params
  })
}

// 根据产品查询档案
export function getArchivesByProduct(productId) {
  return request({
    url: `/archive/product/${productId}`,
    method: 'get'
  })
}

// 根据项目查询档案
export function getArchivesByProject(projectId) {
  return request({
    url: `/archive/project/${projectId}`,
    method: 'get'
  })
}
