import Vue from 'vue'
import VueRouter from 'vue-router'
import Login from '../views/login/index.vue'
import Dish from '../views/dish/index.vue'
import Category from '../views/category/index.vue'
import Order from '../views/order/index.vue'
import Table from '../views/table/index.vue'
import Shop from '../views/shop/index.vue'
import Statistics from '../views/statistics/index.vue'
import Settings from '../views/settings/index.vue'
import Staff from '../views/staff/index.vue'

Vue.use(VueRouter)

const routes = [
  {
    path: '/',
    redirect: '/statistics'
  },
  {
    path: '/login',
    name: 'Login',
    component: Login
  },
  {
    path: '/dish',
    name: 'Dish',
    component: Dish
  },
  {
    path: '/dish-list',
    redirect: '/dish'
  },
  {
    path: '/category',
    name: 'Category',
    component: Category
  },
  {
    path: '/order',
    name: 'Order',
    component: Order
  },
  {
    path: '/product-order',
    redirect: '/order'
  },
  {
    path: '/table',
    name: 'Table',
    component: Table
  },
  {
    path: '/shop',
    name: 'Shop',
    component: Shop
  },
  {
    path: '/shop-info',
    redirect: '/shop'
  },
  {
    path: '/settings',
    name: 'Settings',
    component: Settings
  },
  {
    path: '/staff',
    name: 'Staff',
    component: Staff
  },
  {
    path: '/statistics',
    name: 'Statistics',
    component: Statistics
  },
  {
    path: '*',
    redirect: '/statistics'
  }
]

const router = new VueRouter({
  mode: 'hash',
  base: process.env.BASE_URL,
  routes
})

router.beforeEach((to, from, next) => {
  if (to.path === '/login') {
    next()
    return
  }
  const token = localStorage.getItem('token')
  if (!token) {
    next('/login')
    return
  }
  next()
})

export default router
