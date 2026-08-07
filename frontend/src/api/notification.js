import request from './request'
export const getList = (params) => request.get('/notifications', { params })
export const create = (data) => request.post('/notifications', data)
export const update = (id, data) => request.put(`/notifications/${id}`, data)
export const remove = (id) => request.delete(`/notifications/${id}`)
