import http from './http'
export const createOrder = () => http.post('/orders')
export const payOrder = (id) => http.post(`/orders/${id}/pay`)
export const myOrders = (params) => http.get('/orders/me', { params })
