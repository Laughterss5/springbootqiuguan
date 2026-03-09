import http from './http'
export const login = (u,p,cap) => http.post('/auth/login', null, { params:{ username:u, password:p, captchaId: cap.id, captchaCode: cap.code, captchaTs: cap.ts, captchaSig: cap.sig }})
export const register = (u,p,cap) => http.post('/auth/register', null, { params:{ username:u, password:p, captchaId: cap.id, captchaCode: cap.code, captchaTs: cap.ts, captchaSig: cap.sig }})
export const captcha = () => http.get('/auth/captcha')
