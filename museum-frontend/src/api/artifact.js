import request from '../utils/request'

export const getArtifactList = (params) => {
  return request({
    url: '/artifact/list',
    method: 'get',
    params
  })
}

export const getArtifactDetail = (id) => {
  return request({
    url: `/artifact/${id}`,
    method: 'get'
  })
}

export const addArtifact = (data) => {
  return request({
    url: '/artifact',
    method: 'post',
    data
  })
}

export const updateArtifact = (id, data) => {
  return request({
    url: `/artifact/${id}`,
    method: 'put',
    data
  })
}

export const deleteArtifact = (id) => {
  return request({
    url: `/artifact/${id}`,
    method: 'delete'
  })
}

export const borrowArtifact = (id, museumName) => {
  return request({
    url: `/artifact/${id}/borrow`,
    method: 'post',
    data: { museumName }
  })
}

export const returnArtifact = (id) => {
  return request({
    url: `/artifact/${id}/return`,
    method: 'post'
  })
}










