import request from '../utils/request'

export const getBannerList = () => {
  return request({
    url: '/banner/list',
    method: 'get'
  })
}

export const getBannerPage = (params) => {
  return request({
    url: '/banner/page',
    method: 'get',
    params
  })
}

export const addBanner = (data) => {
  return request({
    url: '/banner',
    method: 'post',
    data
  })
}

export const updateBanner = (id, data) => {
  return request({
    url: `/banner/${id}`,
    method: 'put',
    data
  })
}

export const deleteBanner = (id) => {
  return request({
    url: `/banner/${id}`,
    method: 'delete'
  })
}
