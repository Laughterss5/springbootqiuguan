import { createRouter, createWebHistory } from 'vue-router'
import Login from '../pages/Login.vue'
import Home from '../pages/Home.vue'
import Venues from '../pages/Venues.vue'
import Courts from '../pages/Courts.vue'
import Calendar from '../pages/Calendar.vue'
import VenueDetail from '../pages/VenueDetail.vue'
import Slots from '../pages/Slots.vue'
import Orders from '../pages/Orders.vue'
import Profile from '../pages/Profile.vue'
import Reviews from '../pages/Reviews.vue'
import GoodsList from '../pages/GoodsList.vue'
import GoodsDetail from '../pages/GoodsDetail.vue'
import Cart from '../pages/Cart.vue'
import MyOrders from '../pages/MyOrders.vue'
import AdminDashboard from '../pages/AdminDashboard.vue'
import AdminUsers from '../pages/admin/Users.vue'
import AdminVenues from '../pages/admin/VenuesAdmin.vue'
import AdminCoaches from '../pages/admin/CoachesAdmin.vue'
import AdminCourses from '../pages/admin/CoursesAdmin.vue'
import AdminReservations from '../pages/admin/ReservationsAdmin.vue'
import AdminOrders from '../pages/admin/OrdersAdmin.vue'
import AdminGoods from '../pages/admin/GoodsAdmin.vue'
import Recharge from '../pages/Recharge.vue'
import Coaches from '../pages/Coaches.vue'
import Competitions from '../pages/Competitions.vue'
import Courses from '../pages/Courses.vue'

const routes = [
  { path: '/', redirect: '/home' },
  { path: '/login', component: Login },
  { path: '/home', component: Home, meta: { requiresAuth: true } },
  { path: '/venues', component: Venues, meta: { requiresAuth: true } },
  { path: '/coaches', component: Coaches, meta: { requiresAuth: true } },
  { path: '/competitions', component: Competitions, meta: { requiresAuth: true } },
  { path: '/courses', component: Courses, meta: { requiresAuth: true } },
  { path: '/venues/:id', component: VenueDetail, meta: { requiresAuth: true } },
  { path: '/venues/:id/courts', component: Courts, meta: { requiresAuth: true } },
  { path: '/courts/:id/calendar', component: Calendar, meta: { requiresAuth: true } },
  { path: '/courts/:id/slots', component: Slots, meta: { requiresAuth: true } },
  { path: '/orders', component: Orders, meta: { requiresAuth: true } },
  { path: '/venues/:id/reviews', component: Reviews, meta: { requiresAuth: true } },
  { path: '/profile', component: Profile, meta: { requiresAuth: true } },
  { path: '/goods', component: GoodsList, meta: { requiresAuth: true } },
  { path: '/goods/:id', component: GoodsDetail, meta: { requiresAuth: true } },
  { path: '/cart', component: Cart, meta: { requiresAuth: true } },
  { path: '/my-orders', component: MyOrders, meta: { requiresAuth: true } },
  { path: '/admin/dashboard', component: AdminDashboard, meta: { requiresAuth: true } },
  { path: '/admin/users', component: AdminUsers, meta: { requiresAuth: true } },
  { path: '/admin/venues', component: AdminVenues, meta: { requiresAuth: true } },
  { path: '/admin/coaches', component: AdminCoaches, meta: { requiresAuth: true } },
  { path: '/admin/courses', component: AdminCourses, meta: { requiresAuth: true } },
  { path: '/admin/reservations', component: AdminReservations, meta: { requiresAuth: true } },
  { path: '/admin/orders', component: AdminOrders, meta: { requiresAuth: true } },
  { path: '/admin/goods', component: AdminGoods, meta: { requiresAuth: true } },
  { path: '/recharge', component: Recharge, meta: { requiresAuth: true } },
]

const router = createRouter({ history: createWebHistory(), routes })

router.beforeEach((to, from, next) => {
  if (to.meta.requiresAuth && !localStorage.getItem('token')) next('/login')
  else next()
})

export default router
