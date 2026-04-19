import { createRouter, createWebHistory, RouteRecordRaw } from 'vue-router'

const routes: RouteRecordRaw[] = [
  {
    path: '/',
    redirect: '/login'
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Login.vue')
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('@/views/Register.vue')
  },
  {
    path: '/layout',
    name: 'Layout',
    component: () => import('@/layout/Layout.vue'),
    redirect: '/device',
    children: [
      {
        path: '/device',
        name: 'Device',
        component: () => import('@/views/Device.vue')
      },
      {
        path: '/reservation',
        name: 'Reservation',
        component: () => import('@/views/Reservation.vue')
      },
      {
        path: '/my-reservation',
        name: 'MyReservation',
        component: () => import('@/views/MyReservation.vue')
      },
      {
        path: '/usage-record',
        name: 'UsageRecord',
        component: () => import('@/views/UsageRecord.vue')
      },
      {
        path: '/my-usage-record',
        name: 'MyUsageRecord',
        component: () => import('@/views/MyUsageRecord.vue')
      },
      {
        path: '/fault-report',
        name: 'FaultReport',
        component: () => import('@/views/FaultReport.vue')
      },
      {
        path: '/my-fault-report',
        name: 'MyFaultReport',
        component: () => import('@/views/MyFaultReport.vue')
      },
      {
        path: '/statistics',
        name: 'Statistics',
        component: () => import('@/views/Statistics.vue')
      },
      {
        path: '/profile',
        name: 'Profile',
        component: () => import('@/views/Profile.vue')
      },
      {
        path: '/user-manage',
        name: 'UserManage',
        component: () => import('@/views/UserManage.vue')
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('token')
  const role = localStorage.getItem('role')

  if (to.path === '/login' || to.path === '/register') {
    if (token) {
      next('/layout')
    } else {
      next()
    }
  } else {
    if (!token) {
      next('/login')
    } else {
      if (to.path === '/reservation') {
        if (role === 'ADMIN') {
          next()
        } else {
          next('/my-reservation')
        }
      } else if (to.path === '/my-reservation' || to.path === '/my-usage-record') {
        if (role === 'USER') {
          next()
        } else {
          next('/device')
        }
      } else {
        next()
      }
    }
  }
})

export default router
