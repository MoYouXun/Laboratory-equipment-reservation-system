import request from './request'

export interface Device {
  id: number
  name: string
  model: string
  category: string
  location: string
  status: string
  statusDesc: string
  description: string
  imageUrl: string
  purchaseDate: string
  createTime: string
  updateTime: string
}

export interface DeviceDTO {
  name: string
  model: string
  category: string
  location: string
  status: string
  description: string
  imageUrl: string
  purchaseDate: string
}

export const getDeviceList = (params: any) => {
  return request({
    url: '/device/list',
    method: 'get',
    params
  })
}

export const getDeviceById = (id: number) => {
  return request({
    url: `/device/${id}`,
    method: 'get'
  })
}

export const createDevice = (data: DeviceDTO) => {
  return request({
    url: '/device',
    method: 'post',
    data
  })
}

export const updateDevice = (id: number, data: DeviceDTO) => {
  return request({
    url: `/device/${id}`,
    method: 'put',
    data
  })
}

export const deleteDevice = (id: number) => {
  return request({
    url: `/device/${id}`,
    method: 'delete'
  })
}

export const getDeviceStatusList = () => {
  return request({
    url: '/device/status-list',
    method: 'get'
  })
}
