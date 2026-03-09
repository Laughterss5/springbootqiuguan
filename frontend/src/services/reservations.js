import http from './http'
export const createReservation = (data) => {
  if (typeof data === 'number' || typeof data === 'string') {
     // Backward compatibility if needed, or migration
     return http.post('/reservations', { timeslotId: data })
  }
  return http.post('/reservations', data)
}
export const payReservation = (id) => http.post(`/reservations/${id}/pay`)
export const myReservations = () => http.get('/reservations/me')
