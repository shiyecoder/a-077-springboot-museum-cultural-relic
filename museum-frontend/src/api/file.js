import request from '../utils/request'

export const uploadFiles = (formData) => {
  return request({
    url: '/file/upload',
    method: 'post',
    data: formData,
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}

export const deleteFile = (fileUrl) => {
  return request({
    url: '/file/delete',
    method: 'delete',
    params: { fileUrl }
  })
}












