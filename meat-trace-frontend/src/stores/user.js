import { defineStore } from 'pinia'

export const roleOptions = [
  { label: '系统管理员', role: 'ADMIN', name: '系统管理员', enterprise: '东软食品溯源平台', home: '/dashboard' },
  { label: '养殖企业', role: 'BREEDING', name: '养殖管理员', enterprise: '冀鲜源养殖场', home: '/breeding', account: 'breeding' },
  { label: '屠宰企业', role: 'SLAUGHTER', name: '屠宰管理员', enterprise: '安平肉联屠宰厂', home: '/slaughter', account: 'slaughter' },
  { label: '批发商', role: 'WHOLESALE', name: '批发管理员', enterprise: '华北冷链批发中心', home: '/wholesale', account: 'wholesale' },
  { label: '零售商', role: 'RETAIL', name: '零售管理员', enterprise: '万家生鲜超市', home: '/retail', account: 'retail' },
]

export const useUserStore = defineStore('user', {
  state: () => ({
    user: {
      name: localStorage.getItem('nfts_name') || '系统管理员',
      role: localStorage.getItem('nfts_role') || 'ADMIN',
      enterprise: localStorage.getItem('nfts_enterprise') || '东软食品溯源平台',
    },
    token: localStorage.getItem('nfts_token') || '',
  }),
  getters: {
    roleLabel: (state) => roleOptions.find((item) => item.role === state.user.role)?.label || '系统管理员',
    homePath: (state) => roleOptions.find((item) => item.role === state.user.role)?.home || '/dashboard',
  },
  actions: {
    setRole(role) {
      const nextRole = roleOptions.find((item) => item.role === role) || roleOptions[0]
      this.user = {
        name: nextRole.name,
        role: nextRole.role,
        enterprise: nextRole.enterprise,
      }
    },
    setLoginUser(loginUser) {
      this.user = {
        name: loginUser.name,
        role: loginUser.role,
        enterprise: loginUser.enterprise,
      }
      this.token = loginUser.token || ''
      localStorage.setItem('nfts_token', this.token)
      localStorage.setItem('nfts_name', this.user.name)
      localStorage.setItem('nfts_role', this.user.role)
      localStorage.setItem('nfts_enterprise', this.user.enterprise)
    },
    logout() {
      this.user = {
        name: '系统管理员',
        role: 'ADMIN',
        enterprise: '东软食品溯源平台',
      }
      this.token = ''
      localStorage.removeItem('nfts_token')
      localStorage.removeItem('nfts_name')
      localStorage.removeItem('nfts_role')
      localStorage.removeItem('nfts_enterprise')
    },
  },
})
