import request from './request'
export const getList = (params) => request.get('/registrations', { params })
export const getMy = (params) => request.get('/registrations/my', { params })
export const getByActivity = (activityId, params) => request.get(`/registrations/activity/${activityId}`, { params })
export const create = (data) => request.post('/registrations', data)
export const update = (id, data) => request.put(`/registrations/${id}`, data)
export const remove = (id) => request.delete(`/registrations/${id}`)
export const checkin = (id, lat, lng) => request.post(`/registrations/${id}/checkin`, { lat, lng })
export const approve = (id) => request.post(`/registrations/${id}/approve`)
export const reject = (id, reason) => request.post(`/registrations/${id}/reject`, { reason })
export const cancel = (id) => request.post(`/registrations/${id}/cancel`)
export const exportExcel = (activityId) => {
  const token = localStorage.getItem('token')
  return fetch(`/api/registrations/export?activityId=${activityId}`, {
    headers: { Authorization: `Bearer ${token}` }
  }).then(res => {
    const filename = res.headers.get('Content-Disposition')?.match(/filename="?([^"]+)"?/)?.[1] || '报名名单.xlsx'
    return res.blob().then(blob => ({ blob, filename: decodeURIComponent(filename.replace(/\+/g, ' ')) }))
  })
}
