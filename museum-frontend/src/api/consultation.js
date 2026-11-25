import request from '../utils/request'

export const createConsultation = (data) => {
  return request({
    url: '/consultation',
    method: 'post',
    data
  })
}

export const getMyConsultations = (params) => {
  return request({
    url: '/consultation/my',
    method: 'get',
    params
  })
}

export const getAllConsultations = (params) => {
  return request({
    url: '/consultation/list',
    method: 'get',
    params
  })
}

export const replyConsultation = (id, answer) => {
  return request({
    url: `/consultation/${id}/reply`,
    method: 'put',
    data: { answer }
  })
}












