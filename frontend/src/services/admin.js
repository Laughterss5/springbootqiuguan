import http from './http'
export const venueCount = () => http.get('/admin/metrics/venues/count')
export const last7daysOrders = () => http.get('/admin/metrics/orders/last7days')
