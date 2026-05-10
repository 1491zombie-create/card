import { createRouter, createWebHistory } from 'vue-router'
import Home from '../views/Home.vue'

const routes = [
  {
    path: '/',
    name: 'Home',
    component: Home
  },
  {
    path: '/card/:id',
    name: 'CardDetail',
    component: () => import('../views/CardDetail.vue')
  },
  {
    path: '/user',
    name: 'UserCenter',
    component: () => import('../views/UserCenter.vue'),
    meta: {
      requiresAuth: true
    }
  },
  {
    path: '/cart',
    name: 'Cart',
    component: () => import('../views/Cart.vue'),
    meta: {
      requiresAuth: true
    }
  },
  {
    path: '/order',
    name: 'Order',
    component: () => import('../views/Order.vue'),
    meta: {
      requiresAuth: true
    }
  },
  {
    path: '/order/:id',
    name: 'OrderDetail',
    component: () => import('../views/OrderDetail.vue'),
    meta: {
      requiresAuth: true
    }
  },
  {
    path: '/order/confirm',
    name: 'OrderConfirm',
    component: () => import('../views/OrderConfirm.vue'),
    meta: {
      requiresAuth: true
    }
  },
  {
    path: '/payment-success',
    name: 'PaymentSuccess',
    component: () => import('../views/PaymentSuccess.vue'),
    meta: {
      requiresAuth: true
    }
  },
  {
    path: '/category/:category',
    name: 'Category',
    component: () => import('../views/Category.vue')
  },
  {
    path: '/message',
    name: 'Message',
    component: () => import('../views/Message.vue'),
    meta: {
      requiresAuth: true
    }
  },
  {
    path: '/search',
    name: 'Search',
    component: () => import('../views/Search.vue')
  },
  {
    path: '/publish',
    name: 'PublishCard',
    component: () => import('../views/PublishCard.vue'),
    meta: {
      requiresAuth: true
    }
  },
  {
    path: '/seller/orders',
    name: 'SellerOrders',
    component: () => import('../views/SellerOrders.vue'),
    meta: {
      requiresAuth: true,
      requiresSeller: true
    }
  },
  {
    path: '/seller/products',
    name: 'SellerProducts',
    component: () => import('../views/SellerProducts.vue'),
    meta: {
      requiresAuth: true,
      requiresSeller: true
    }
  },
  {
    path: '/seller/:sellerId',
    name: 'SellerProfile',
    component: () => import('../views/SellerProfile.vue')
  },
  {
    path: '/edit/:id',
    name: 'EditCard',
    component: () => import('../views/PublishCard.vue'),
    meta: {
      requiresAuth: true
    }
  },
  {
    path: '/admin',
    name: 'AdminPanel',
    component: () => import('../views/AdminPanel.vue'),
    meta: {
      requiresAuth: true,
      requiresAdmin: true
    }
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/Login.vue')
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('../views/Register.vue')
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫
router.beforeEach((to, from, next) => {
  const isLoggedIn = localStorage.getItem('isLoggedIn') === 'true'
  const user = JSON.parse(localStorage.getItem('user') || 'null')
  
  // 检查是否需要登录
  if (to.meta.requiresAuth && !isLoggedIn) {
    // 保存重定向地址
    next({ path: '/login', query: { redirect: to.fullPath } })
    return
  }
  
  // 检查是否需要管理员权限
  if (to.meta.requiresAdmin && (!user || user.role !== 'admin')) {
    next({ path: '/' })
    return
  }
  
  // 检查是否需要卖家权限
  if (to.meta.requiresSeller && (!user || user.role !== 'seller')) {
    next({ path: '/' })
    return
  }
  
  next()
})

export default router
