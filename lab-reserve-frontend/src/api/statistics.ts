import request from './request'

export interface DeviceUsageStatistics {
  deviceId: number
  deviceName: string
  usageCount: number
  totalDuration: number
  utilizationRate: number
}

export interface ReservationStatistics {
  date: string
  reservationCount: number
  approvedCount: number
  pendingCount: number
  completedCount: number
}

export interface DeviceStatusStatistics {
  totalDevices: number
  availableDevices: number
  inUseDevices: number
  maintenanceDevices: number
}

export const getDeviceUsageStatistics = (params: any) => {
  return request({
    url: '/statistics/device-usage',
    method: 'get',
    params
  })
}

export const getReservationStatisticsByDate = (params: any) => {
  return request({
    url: '/statistics/reservation-by-date',
    method: 'get',
    params
  })
}

export const getReservationStatisticsByDevice = (params: any) => {
  return request({
    url: '/statistics/reservation-by-device',
    method: 'get',
    params
  })
}

export const getTotalUsers = () => {
  return request({
    url: '/statistics/total-users',
    method: 'get'
  })
}

export const getDeviceStatusStatistics = () => {
  return request({
    url: '/statistics/device-status',
    method: 'get'
  })
}

export const getReservationTimeDistribution = (params: any) => {
  return request({
    url: '/statistics/time-distribution',
    method: 'get',
    params
  })
}
