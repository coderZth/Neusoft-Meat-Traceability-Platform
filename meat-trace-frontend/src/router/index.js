import { createRouter, createWebHistory } from 'vue-router'
import AdminLayout from '../layout/AdminLayout.vue'
import LoginView from '../views/login/LoginView.vue'
import DashboardView from '../views/dashboard/DashboardView.vue'
import EnterpriseView from '../views/enterprise/EnterpriseView.vue'
import BatchView from '../views/batches/BatchView.vue'
import TraceCodeView from '../views/trace/TraceCodeView.vue'
import TraceSearchView from '../views/public/TraceSearchView.vue'
import { useUserStore } from '../stores/user'

const roleAccess = {
  ADMIN: ['dashboard', 'enterprise', 'breeding', 'slaughter', 'wholesale', 'retail', 'trace-code'],
  BREEDING: ['breeding'],
  SLAUGHTER: ['slaughter'],
  WHOLESALE: ['wholesale'],
  RETAIL: ['retail', 'trace-code'],
}

const routes = [
  { path: '/', redirect: '/dashboard' },
  { path: '/login', name: 'login', component: LoginView },
  { path: '/trace-query', name: 'trace-query', component: TraceSearchView },
  {
    path: '/',
    component: AdminLayout,
    children: [
      { path: 'dashboard', name: 'dashboard', component: DashboardView },
      { path: 'enterprise', name: 'enterprise', component: EnterpriseView },
      { path: 'breeding', name: 'breeding', component: BatchView, meta: { batchType: 'breeding' } },
      { path: 'slaughter', name: 'slaughter', component: BatchView, meta: { batchType: 'slaughter' } },
      { path: 'wholesale', name: 'wholesale', component: BatchView, meta: { batchType: 'wholesale' } },
      { path: 'retail', name: 'retail', component: BatchView, meta: { batchType: 'retail' } },
      { path: 'trace-code', name: 'trace-code', component: TraceCodeView },
    ],
  },
]

const router = createRouter({
  history: createWebHistory(),
  routes,
})

router.beforeEach((to) => {
  if (to.name === 'login' || to.name === 'trace-query') return true

  const userStore = useUserStore()
  const allowedNames = roleAccess[userStore.user.role] || roleAccess.ADMIN
  if (typeof to.name === 'string' && !allowedNames.includes(to.name)) {
    return userStore.homePath
  }

  return true
})

export default router
