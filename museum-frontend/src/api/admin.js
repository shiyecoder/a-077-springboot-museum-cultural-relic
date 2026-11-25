import request from '../utils/request'

export const getStatistics = () => {
  return request({
    url: '/admin/statistics',
    method: 'get'
  })
}












