import request from '../utils/request'

export const createAppointment = (data) => {
  return request({
    url: '/appointment',
    method: 'post',
    data
  })
}

export const getMyAppointments = (params) => {
  return request({
    url: '/appointment/my',
    method: 'get',
    params
  })
}

export const getAllAppointments = (params) => {
  return request({
    url: '/appointment/list',
    method: 'get',
    params
  })
}

export const auditAppointment = (id, status, remark) => {
  return request({
    url: `/appointment/${id}/audit`,
    method: 'put',
    params: { status, remark }
  })
}

export const cancelAppointment = (id) => {
  return request({
    url: `/appointment/${id}`,
    method: 'delete'
  })
}

export const getAppointmentStatistics = () => {
  return request({
    url: '/appointment/statistics',
    method: 'get'
  })
}

