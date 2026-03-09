import http from './http'
export const createReview = (payload) => http.post('/reviews', payload)
export const listByVenue = (venueId) => http.get(`/reviews/venue/${venueId}`)
