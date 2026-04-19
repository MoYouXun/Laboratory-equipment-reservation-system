import request from './request'

export interface Reservation {
  id: number
  userId: number
  deviceId: number
  deviceName: string
  startTime: string
  endTime: string
  status: string
  statusDesc: string
  purpose: string
  remark: string
  createTime: string
  updateTime: string
}

export interface ReservationDTO {
  deviceId: number
  startTime: string
  endTime: string
  purpose: string
  remark: string
}

export const getReservationList = (params: any) => {
  return request({
    url: '/reservation/list',
    method: 'get',
    params
  })
}

export const getReservationById = (id: number) => {
  return request({
    url: `/reservation/${id}`,
    method: 'get'
  })
}

export const createReservation = (data: ReservationDTO) => {
  return request({
    url: '/reservation',
    method: 'post',
    data
  })
}

export const approveReservation = (id: number, remark: string) => {
  return request({
    url: `/reservation/${id}/approve`,
    method: 'put',
    params: { approved: true, remark }
  })
}

export const rejectReservation = (id: number, remark: string) => {
  return request({
    url: `/reservation/${id}/approve`,
    method: 'put',
    params: { approved: false, remark }
  })
}

export const cancelReservation = (id: number) => {
  return request({
    url: `/reservation/${id}/cancel`,
    method: 'put'
  })
}

export const completeReservation = (id: number) => {
  return request({
    url: `/reservation/${id}/complete`,
    method: 'put'
  })
}

export const deleteReservation = (id: number) => {
  return request({
    url: `/reservation/${id}`,
    method: 'delete'
  })
}

export const getReservationStatusList = () => {
  return request({
    url: '/reservation/status-list',
    method: 'get'
  })
}

export const batchApprove = (approveIds: number[], rejectIds: number[]) => {
  return request({
    url: '/reservation/batch-approve',
    method: 'post',
    data: { approveIds, rejectIds }
  })
}
