import http from './http'
export const listAvailable = (courtId, date) => http.get(`/timeslots/available/${courtId}`, { params:{ date }})
