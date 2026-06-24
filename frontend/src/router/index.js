import { createRouter, createWebHistory } from 'vue-router'
import { useAuthStore } from '../stores/auth'

const routes = [
  { path: '/',           name: 'Home',       component: () => import('../views/HomeView.vue') },
  { path: '/jobs/:id',   name: 'JobDetails', component: () => import('../views/JobDetailsView.vue') },
  { path: '/login',      name: 'Login',      component: () => import('../views/auth/LoginView.vue') },
  { path: '/register',   name: 'Register',   component: () => import('../views/auth/RegisterView.vue') },

  // Seeker
  {
    path: '/seeker/dashboard',
    name: 'SeekerDashboard',
    component: () => import('../views/seeker/SeekerDashboard.vue'),
    meta: { requiresAuth: true, role: 'ROLE_SEEKER' }
  },
  {
    path: '/seeker/resume',
    name: 'ResumeBuilder',
    component: () => import('../views/seeker/ResumeBuilder.vue'),
    meta: { requiresAuth: true, role: 'ROLE_SEEKER' }
  },

  // Employer
  {
    path: '/employer/dashboard',
    name: 'EmployerDashboard',
    component: () => import('../views/employer/EmployerDashboard.vue'),
    meta: { requiresAuth: true, role: 'ROLE_EMPLOYER' }
  },
  {
    path: '/employer/post-job',
    name: 'JobPost',
    component: () => import('../views/employer/JobPostView.vue'),
    meta: { requiresAuth: true, role: 'ROLE_EMPLOYER' }
  },
  {
    path: '/employer/applications',
    name: 'ApplicationsTracker',
    component: () => import('../views/employer/ApplicationsTracker.vue'),
    meta: { requiresAuth: true, role: 'ROLE_EMPLOYER' }
  },

  // Admin
  {
    path: '/admin/dashboard',
    name: 'AdminDashboard',
    component: () => import('../views/admin/AdminDashboard.vue'),
    meta: { requiresAuth: true, role: 'ROLE_ADMIN' }
  },
  {
    path: '/admin/jobs',
    name: 'AdminJobs',
    component: () => import('../views/admin/AdminJobs.vue'),
    meta: { requiresAuth: true, role: 'ROLE_ADMIN' }
  },
  {
    path: '/admin/applications',
    name: 'AdminApplications',
    component: () => import('../views/admin/AdminApplications.vue'),
    meta: { requiresAuth: true, role: 'ROLE_ADMIN' }
  },

  { path: '/:pathMatch(.*)*', redirect: '/' }
]

const router = createRouter({
  history: createWebHistory(),
  routes,
  scrollBehavior: () => ({ top: 0 })
})

router.beforeEach((to, from, next) => {
  const auth = useAuthStore()
  if (to.meta.requiresAuth && !auth.isLoggedIn) {
    return next('/login')
  }
  if (to.meta.role && auth.user?.role !== to.meta.role) {
    return next('/')
  }
  if ((to.name === 'Login' || to.name === 'Register') && auth.isLoggedIn) {
    if (auth.isAdmin) return next('/admin/dashboard')
    if (auth.isEmployer) return next('/employer/dashboard')
    if (auth.isSeeker) return next('/seeker/dashboard')
  }
  next()
})

export default router
