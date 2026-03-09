import http from './http'
export const listAnnouncements = (params) => http.get('/announcements', { params })
