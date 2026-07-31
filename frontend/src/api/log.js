import request from '../utils/request'

// 分页查询操作日志
export function getLogPage(params) {
  return request({
    url: '/log/page',
    method: 'get',
    params
  })
}

// 导出操作日志
export function exportLogs(params) {
  return request({
    url: '/log/export',
    method: 'get',
    params,
    responseType: 'blob'
  })
}
