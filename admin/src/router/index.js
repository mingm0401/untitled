import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  { path: '/login', name: 'Login', component: () => import('@/views/Login.vue') },
  {
    path: '/', name: 'Layout', component: () => import('@/views/Layout.vue'),
    redirect: '/dashboard',
    children: [
      { path: 'dashboard', name: 'Dashboard', component: () => import('@/views/Dashboard.vue'), meta: { title: '数据统计' } },
      { path: 'users', name: 'Users', component: () => import('@/views/Users.vue'), meta: { title: '用户管理', roles: ['super_admin', 'user_admin'] } },
      { path: 'clubs', name: 'Clubs', component: () => import('@/views/Clubs.vue'), meta: { title: '社团管理', roles: ['super_admin', 'club_admin'] } },
      { path: 'venues', name: 'Venues', component: () => import('@/views/Venues.vue'), meta: { title: '场地管理', roles: ['super_admin', 'venue_admin'] } },
      { path: 'activities', name: 'Activities', component: () => import('@/views/Activities.vue'), meta: { title: '活动管理', roles: ['super_admin', 'club_admin'] } },
      { path: 'members', name: 'Members', component: () => import('@/views/Members.vue'), meta: { title: '成员审核', roles: ['super_admin', 'club_admin'] } },
      { path: 'suggestions', name: 'Suggestions', component: () => import('@/views/Suggestions.vue'), meta: { title: '建议管理', roles: ['super_admin', 'club_admin'] } },
      { path: 'venue-suggestions', name: 'VenueSuggestions', component: () => import('@/views/VenueSuggestions.vue'), meta: { title: '场地建议', roles: ['super_admin', 'venue_admin'] } },
      { path: 'leader-settings', name: 'LeaderSettings', component: () => import('@/views/LeaderSettings.vue'), meta: { title: '社团负责人设置', roles: ['super_admin'] } },
      { path: 'profile', name: 'EditProfile', component: () => import('@/views/EditProfile.vue'), meta: { title: '修改个人信息' } },
    ]
  }
]

const router = createRouter({ history: createWebHistory(), routes })

// 路由守卫
router.beforeEach((to, from, next) => {
  const user = JSON.parse(localStorage.getItem('adminUser') || 'null')
  const token = localStorage.getItem('token')
  if (to.path === '/login') {
    next()
  } else if (!user || !token) {
    next('/login')
  } else {
    if (to.meta.roles && !to.meta.roles.includes(user.role)) {
      next('/dashboard')
    } else {
      next()
    }
  }
})

export default router
