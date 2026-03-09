import http from './http'
export const addItem = (goodsId, quantity=1) => http.post('/cart/items', null, { params:{ goodsId, quantity } })
export const listCart = () => http.get('/cart')
export const clearCart = () => http.delete('/cart')
