import request from '../utils/request'

// 获取项目列表
export function getProjectList(params) {
  return request({
    url: '/project/list',
    method: 'get',
    params
  })
}

// 根据ID获取项目
export function getProjectById(id) {
  return request({
    url: `/project/${id}`,
    method: 'get'
  })
}

// 新增项目
export function createProject(data) {
  return request({
    url: '/project',
    method: 'post',
    data
  })
}

// 修改项目
export function updateProject(data) {
  return request({
    url: '/project',
    method: 'put',
    data
  })
}

// 删除项目
export function deleteProject(id) {
  return request({
    url: `/project/${id}`,
    method: 'delete'
  })
}
