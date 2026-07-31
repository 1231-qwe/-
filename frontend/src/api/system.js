import request from '../utils/request'

/* ============ 分类管理 ============ */

// 获取分类列表
export function getCategoryList(params) {
  return request({
    url: '/category/list',
    method: 'get',
    params
  })
}

// 新增分类
export function createCategory(data) {
  return request({
    url: '/category',
    method: 'post',
    data
  })
}

// 修改分类
export function updateCategory(data) {
  return request({
    url: '/category',
    method: 'put',
    data
  })
}

// 删除分类
export function deleteCategory(id) {
  return request({
    url: `/category/${id}`,
    method: 'delete'
  })
}

/* ============ 备份管理 ============ */

// 手动备份
export function backup() {
  return request({
    url: '/backup',
    method: 'post'
  })
}

// 获取备份记录列表
export function getBackupList(params) {
  return request({
    url: '/backup/list',
    method: 'get',
    params
  })
}

// 下载备份文件
export function downloadBackup(id) {
  return request({
    url: `/backup/download/${id}`,
    method: 'get',
    responseType: 'blob'
  })
}

/* ============ 文件管理 ============ */

// 上传文件
export function uploadFile(formData) {
  return request({
    url: '/file/upload',
    method: 'post',
    data: formData,
    headers: { 'Content-Type': 'multipart/form-data' }
  })
}

// 下载文件
export function downloadFile(attachmentId) {
  return request({
    url: `/file/download/${attachmentId}`,
    method: 'get',
    responseType: 'blob'
  })
}
