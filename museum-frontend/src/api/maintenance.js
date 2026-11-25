import request from '../utils/request'

export const addMaintenance = (data) => {
  return request({
    url: '/maintenance',
    method: 'post',
    data
  })
}

export const getMaintenanceList = (params) => {
  return request({
    url: '/maintenance/list',
    method: 'get',
    params
  })
}

export const updateMaintenance = (id, data) => {
  return request({
    url: `/maintenance/${id}`,
    method: 'put',
    data
  })
}

export const deleteMaintenance = (id) => {
  return request({
    url: `/maintenance/${id}`,
    method: 'delete'
  })
}

export const exportMaintenance = (params) => {
  return request({
    url: '/maintenance/export',
    method: 'get',
    params,
    responseType: 'blob'
  }).then(res => {
    const blob = new Blob([res], { type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet' })
    const url = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = '维护记录.xlsx'
    link.click()
    window.URL.revokeObjectURL(url)
  })
}

