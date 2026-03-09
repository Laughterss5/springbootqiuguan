import http from './http'
export const getMe = () => http.get('/me')
export const updateMe = (payload) => http.put('/me', payload)
