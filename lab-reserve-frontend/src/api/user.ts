import request from './request'

export interface LoginRequest {
  username: string
  password: string
}

export interface LoginResponse {
  token: string
  userId: number
  username: string
  realName: string
  role: string
}

export interface User {
  id: number
  username: string
  realName: string
  role: string
  email: string
  phone: string
}

export const login = (data: LoginRequest) => {
  return request.post<LoginResponse>('/user/login', data)
}

export const getUserInfo = () => {
  return request.get<User>('/user/info')
}

export const register = (data: User) => {
  return request.post<User>('/user/register', data)
}

export const updateUser = (id: number, data: any) => {
  return request({
    url: `/user/${id}`,
    method: 'put',
    data
  })
}

export const updatePassword = (id: number, oldPassword: string, newPassword: string) => {
  return request({
    url: `/user/${id}/password`,
    method: 'put',
    data: { oldPassword, newPassword }
  })
}

export const getUserList = (params: any) => {
  return request({
    url: '/user/list',
    method: 'get',
    params
  })
}

export const deleteUser = (id: number) => {
  return request({
    url: `/user/${id}`,
    method: 'delete'
  })
}
