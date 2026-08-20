import { createRouter, createWebHistory } from 'vue-router'
import Home from '../views/Home.vue'
import Login from '../views/Login.vue'
import Cart from '../views/Cart.vue'
import Orders from '../views/Orders.vue'
import Profile from '../views/Profile.vue'

const router = createRouter({
  history: createWebHistory(),
  routes: [{ path: '/', component: Home }, { path: '/login', component: Login }, { path: '/cart', component: Cart, meta: { requiresAuth: true } }, { path: '/orders', component: Orders, meta: { requiresAuth: true } }, { path: '/profile', component: Profile, meta: { requiresAuth: true } }]
})
router.beforeEach((to) => { if (to.meta.requiresAuth && !localStorage.getItem('mall_token')) return '/login' })
export default router