import { createRouter, createWebHistory, RouteRecordRaw } from 'vue-router'
import Layout from '../layout/Layout.vue'

const routes: Array<RouteRecordRaw> = [
  {
    path: '/',
    redirect: '/login',
  },
  {
    path: '/back',
    name: '后台首页',
    component: Layout,
    redirect: '/dashboard',
    children: [
      {
        path: '/sys/user',
        name: '用户管理',
        component: () => import('@/views/sys/user/SysUserView.vue')
      },
      {
        path: '/dashboard',
        name: 'Dashboard',
        component: () => import('@/views/DashboardView.vue')
      },
      {
        path: '/userInfo',
        name: '个人信息',
        component: () => import('@/views/sys/user/SysUserInfoView.vue')
      },
      {
        path: '/sys/role',
        name: '角色管理',
        component: () => import('@/views/sys/role/SysRoleView.vue')
      },
      {
        path: '/sys/log',
        name: '日志管理',
        component: () => import('@/views/sys/log/SysLogView.vue')
      },
      {
        path: '/h/user',
        name: '前台用户管理',
        component: () => import('@/views/h/user/HUserView.vue')
      },
      {
        path: '/h/room',
        name: '房源管理',
        component: () => import('@/views/h/room/HRoomView.vue')
      },
      {
        path: '/h/order',
        name: '所有订单',
        component: () => import('@/views/h/order/HOrderView.vue')
      },
    ]
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('@/views/sys/user/Register.vue')
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/sys/user/Login.vue')
  },
  {
    // 404页面配置
    path: "/:pathMatch(.*)",
    name: "NotFound",
    component: () => import("@/views/error/NotFound.vue"),
  }

]

const router = createRouter({
  history: createWebHistory(process.env.BASE_URL),
  routes
})

export default router
