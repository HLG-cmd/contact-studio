import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  { path: '/login', component: () => import('./views/Login.vue') },
  {
    path: '/',
    component: () => import('./views/Layout.vue'),
    redirect: '/home',
    children: [
      { path: 'home', component: () => import('./views/Home.vue'), meta: { title: '工作台' } },
      { path: 'contact', component: () => import('./views/Contact.vue'), meta: { title: '联系人' } },
      { path: 'group', component: () => import('./views/Group.vue'), meta: { title: '分组管理' } },
      { path: 'user', component: () => import('./views/User.vue'), meta: { title: '用户管理', admin: true } }
    ]
  }
]

const router = createRouter({ history: createWebHistory(), routes })

router.beforeEach((to) => {
  const token = localStorage.getItem('token')
  if (to.path !== '/login' && !token) return '/login'
  if (to.meta.admin) {
    const u = JSON.parse(localStorage.getItem('user') || '{}')
    if (u.role !== 'ADMIN') return '/home'
  }
})

export default router
