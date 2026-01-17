import { createRouter, createWebHistory } from 'vue-router'

import UserLoginLogin from '../components/user/UserLogin.vue'
import UserRegisterRegister from '../components/user/UserRegister.vue'
import UserProfile from '../components/user/UserProfile.vue'
import Wiki from '../components/user/Wiki.vue'
import Shop from '../components/user/Shop.vue'
import Orders from '../components/user/Orders.vue'
import Services from '../components/user/Services.vue'
import Bookings from '../components/user/Bookings.vue'

import AdminLogin from '../components/admin/AdminLogin.vue'
import AdminLayout from '../components/admin/AdminLayout.vue'
import AdminDashboard from '../components/admin/AdminDashboard.vue'
import AdminPets from '@/components/admin/AdminPets.vue'
import AdminShop from '@/components/admin/AdminShop.vue'
import AdminServices from '@/components/admin/AdminServices.vue'
import AdminUsers from '@/components/admin/AdminUsers.vue'
import AdminShipment from '@/components/admin/AdminShipment.vue'
import AdminAppointments from '@/components/admin/AdminAppointments.vue'
import AdminRating from '@/components/admin/AdminRating.vue'

import Home from '../views/Home.vue'


const routes = [
  { path: '/', component: Home },

  { path: '/user/login', component: UserLoginLogin },
  { path: '/register/user', component: UserRegisterRegister },
  { path: '/user/profile', component: UserProfile },
  { path: '/user/wiki', component: Wiki },
  { path: '/user/shop', component: Shop },
  { path: '/user/orders', component: Orders },
  { path: '/user/services', component: Services },
  { path: '/user/bookings', component: Bookings },

  { path: '/login/admin', component: AdminLogin },
  {
    path: '/admin',
    component: AdminLayout,
    children: [
      {
        path: 'dashboard',
        name: 'AdminDashboard',
        component: AdminDashboard
      },
      {
        path: 'pets',
        name: 'AdminPets',
        component: AdminPets
      },
      {
        path: 'shop',
        name: 'AdminShop',
        component: AdminShop
      },
      {
        path: 'services',
        name: 'AdminServices',
        component: AdminServices
      },
      {
        path: 'users',
        name: 'AdminUsers',
        component: AdminUsers
      },
      {
        path: 'shipment',
        name: 'AdminShipment',
        component: AdminShipment
      },
      {
        path: 'appointments',
        name: 'AdminAppointments',
        component: AdminAppointments
      },
      {
        path: 'rating',
        name: 'AdminRating',
        component: AdminRating
      },
    ]
  },
]

const router = createRouter({
  history: createWebHistory(),
  routes,
})

export default router
