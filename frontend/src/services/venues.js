import http from './http'
export const listVenues = (params) => http.get('/venues/search', { params })
export const listCourts = (venueId) => http.get(`/courts/by-venue/${venueId}`)
