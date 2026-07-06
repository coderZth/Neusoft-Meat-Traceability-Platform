<script setup>
import { computed, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import {
  ArrowDown,
  Bell,
  Box,
  DataBoard,
  DocumentChecked,
  Files,
  Expand,
  Fold,
  Grid,
  House,
  OfficeBuilding,
  Operation,
  PriceTag,
  Search,
  Setting,
  SwitchButton,
  Warning,
  Van,
} from '@element-plus/icons-vue'
import { useUserStore } from '../stores/user'
import { useUiStore } from '../stores/ui'
import { logoutApi } from '../api/auth'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const uiStore = useUiStore()
const sidebarCollapsed = ref(false)
const settingsVisible = ref(false)
const collapsedGroups = reactive({})

const notifications = ref([
  { id: 1, title: '零售批次待生成溯源码', desc: 'LS20260704002 仍处于待生成状态', path: '/trace-code', tone: 'warn' },
  { id: 2, title: '批发批次待零售确认', desc: 'PF20260702004 尚未完成零售流转', path: '/wholesale', tone: 'info' },
  { id: 3, title: '屠宰批次待批发确认', desc: 'TZ20260702003 等待批发商入库', path: '/slaughter', tone: 'info' },
])

const menuGroups = [
  {
    title: '工作台',
    items: [{ path: '/dashboard', label: '工作台', icon: DataBoard }],
  },
  {
    title: '养殖企业模块',
    items: [
      { path: '/breeding', label: '批次列表', icon: House },
      { path: '/enterprise', label: '企业档案', icon: OfficeBuilding },
    ],
  },
  {
    title: '流通环节模块',
    items: [
      { path: '/slaughter', label: '屠宰批次', icon: Operation },
      { path: '/wholesale', label: '批发批次', icon: Van },
      { path: '/retail', label: '零售批次', icon: PriceTag },
    ],
  },
  {
    title: '溯源与设置',
    items: [
      { path: '/trace-code', label: '溯源码管理', icon: Search },
      { path: '/trace-query', label: '公开查询页', icon: Grid },
    ],
  },
]

const roleMenus = {
  ADMIN: ['/dashboard', '/enterprise', '/breeding', '/slaughter', '/wholesale', '/retail', '/trace-code', '/trace-query'],
  BREEDING: ['/breeding', '/trace-query'],
  SLAUGHTER: ['/slaughter', '/trace-query'],
  WHOLESALE: ['/wholesale', '/trace-query'],
  RETAIL: ['/retail', '/trace-code', '/trace-query'],
}

const visibleMenuGroups = computed(() => {
  const allowedPaths = roleMenus[userStore.user.role] || roleMenus.ADMIN
  return menuGroups
    .map((group) => ({
      ...group,
      items: group.items.filter((item) => allowedPaths.includes(item.path)),
    }))
    .filter((group) => group.items.length)
})

const activePath = computed(() => route.path)
const pageTitle = computed(() => {
  const map = {
    '/dashboard': '实时动态',
    '/enterprise': '企业档案',
    '/breeding': '养殖批次流',
    '/slaughter': '屠宰批次流',
    '/wholesale': '批发批次流',
    '/retail': '零售批次流',
    '/trace-code': '溯源码管理',
  }
  return map[route.path] || '工作台'
})

const sidebarWidth = computed(() => (sidebarCollapsed.value ? '72px' : '178px'))
const unreadCount = computed(() => notifications.value.length)

function toggleGroup(title) {
  collapsedGroups[title] = !collapsedGroups[title]
}

async function logout() {
  try {
    await logoutApi()
  } catch {
    // 本地退出不依赖后端响应。
  }
  userStore.logout()
  router.push('/login')
}

function goNotification(item) {
  router.push(item.path)
}

function clearNotifications() {
  notifications.value = []
}
</script>

<template>
  <el-container class="neo-shell" :class="{ 'light-mode': !uiStore.darkMode }">
    <el-aside :width="sidebarWidth" class="neo-sidebar" :class="{ collapsed: sidebarCollapsed }">
      <div class="neuedu-logo">
        <span v-if="!sidebarCollapsed">Neuedu</span>
        <span v-else>N</span>
      </div>
      <nav class="neo-nav">
        <section v-for="group in visibleMenuGroups" :key="group.title" class="nav-group">
          <button class="nav-group-title" type="button" @click="toggleGroup(group.title)">
            <el-icon><Files /></el-icon>
            <span v-if="!sidebarCollapsed">{{ group.title }}</span>
            <el-icon v-if="!sidebarCollapsed" class="fold" :class="{ folded: collapsedGroups[group.title] }"><ArrowDown /></el-icon>
          </button>
          <router-link
            v-show="!collapsedGroups[group.title]"
            v-for="item in group.items"
            :key="item.path"
            :to="item.path"
            class="nav-item"
            :class="{ active: activePath === item.path }"
            :title="item.label"
          >
            <el-icon><component :is="item.icon" /></el-icon>
            <span v-if="!sidebarCollapsed">{{ item.label }}</span>
          </router-link>
        </section>
      </nav>
    </el-aside>

    <el-container class="neo-main">
      <el-header class="neo-topbar">
        <div class="title-zone">
          <div class="title-row">
            <button class="icon-btn sidebar-toggle" type="button" @click="sidebarCollapsed = !sidebarCollapsed">
              <el-icon><component :is="sidebarCollapsed ? Expand : Fold" /></el-icon>
            </button>
            <h1>东软肉类食品溯源系统（NFTS）</h1>
          </div>
          <p>工作台 <span>›</span> 批次管理 <span>›</span> {{ pageTitle }}</p>
        </div>
        <div class="top-actions">
          <el-dropdown trigger="click" @command="(command) => command === 'logout' && logout()">
            <button class="user-pill" type="button">
              <span class="avatar">{{ userStore.user.name.slice(0, 1) }}</span>
              {{ userStore.user.name }} - {{ userStore.roleLabel }}
              <el-icon><ArrowDown /></el-icon>
            </button>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item disabled>{{ userStore.user.enterprise }}</el-dropdown-item>
                <el-dropdown-item command="logout" divided>
                  <el-icon><SwitchButton /></el-icon>
                  退出登录
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
          <el-popover
            placement="bottom-end"
            trigger="click"
            width="340"
            popper-class="neo-popover"
          >
            <template #reference>
              <button class="icon-btn" type="button">
                <el-badge :value="unreadCount || ''">
                  <el-icon><Bell /></el-icon>
                </el-badge>
              </button>
            </template>
            <div class="notice-panel">
              <div class="notice-head">
                <strong>消息通知</strong>
                <button type="button" @click="clearNotifications">全部已读</button>
              </div>
              <div v-if="notifications.length" class="notice-list">
                <button
                  v-for="item in notifications"
                  :key="item.id"
                  type="button"
                  class="notice-item"
                  @click="goNotification(item)"
                >
                  <span class="notice-dot" :class="item.tone"></span>
                  <span>
                    <strong>{{ item.title }}</strong>
                    <small>{{ item.desc }}</small>
                  </span>
                </button>
              </div>
              <div v-else class="notice-empty">暂无未读消息</div>
            </div>
          </el-popover>
          <button class="icon-btn" type="button" @click="settingsVisible = true"><el-icon><Setting /></el-icon></button>
        </div>
      </el-header>

      <el-main class="neo-content">
        <router-view />
      </el-main>

      <footer class="neo-footer">
        <span class="verify-badge"><el-icon><Box /></el-icon> 安全溯源验证</span>
        <span>Neuedu Food Traceability Console</span>
      </footer>
    </el-container>

    <el-drawer v-model="settingsVisible" title="系统设置" size="380px" class="neo-settings-drawer">
      <div class="setting-card">
        <div>
          <p>系统名称</p>
          <strong>东软肉类食品溯源系统</strong>
        </div>
        <el-icon><DocumentChecked /></el-icon>
      </div>

      <div class="setting-list">
        <label>
          <span>
            <strong>界面主题</strong>
            <small>{{ uiStore.darkMode ? '当前为深色模式' : '当前为浅色模式' }}</small>
          </span>
          <el-switch
            :model-value="uiStore.darkMode"
            active-text="深色"
            inactive-text="浅色"
            inline-prompt
            @change="uiStore.setDarkMode"
          />
        </label>
        <label>
          <span>
            <strong>操作提示</strong>
            <small>新增、导入、作废时显示提示</small>
          </span>
          <el-switch :model-value="uiStore.operationTips" @change="uiStore.setOperationTips" />
        </label>
        <label>
          <span>
            <strong>导入校验</strong>
            <small>导入前检查批号、上游批次与必填项</small>
          </span>
          <el-switch :model-value="uiStore.importValidate" @change="uiStore.setImportValidate" />
        </label>
      </div>

      <div class="system-meta">
        <h3>运行信息</h3>
        <p><span>后端地址</span><strong>http://127.0.0.1:8080</strong></p>
        <p><span>前端地址</span><strong>http://127.0.0.1:5173</strong></p>
        <p><span>数据来源</span><strong>MySQL · meat_trace_system</strong></p>
        <p><span>缓存服务</span><strong>Redis 已预留</strong></p>
      </div>

      <div class="setting-tip">
        <el-icon><Warning /></el-icon>
        当前用户模块仍为演示登录，业务数据已接入 MySQL。
      </div>
    </el-drawer>
  </el-container>
</template>

<style scoped>
.neo-shell {
  position: relative;
  min-height: 100vh;
  overflow: hidden;
  background:
    radial-gradient(circle at 44% 26%, rgba(62, 93, 115, 0.28), transparent 28%),
    radial-gradient(circle at 75% 82%, rgba(18, 133, 109, 0.13), transparent 34%),
    linear-gradient(135deg, #141821 0%, #20242d 48%, #151922 100%);
  color: #d9e0ea;
}

.neo-shell::before {
  content: '';
  position: absolute;
  inset: 0;
  pointer-events: none;
  opacity: 0.38;
  background-image:
    radial-gradient(circle, rgba(122, 149, 169, 0.42) 0 2px, transparent 3px),
    linear-gradient(30deg, transparent 0 46%, rgba(83, 118, 143, 0.2) 46% 47%, transparent 47%),
    linear-gradient(150deg, transparent 0 47%, rgba(83, 118, 143, 0.18) 47% 48%, transparent 48%);
  background-size: 160px 120px, 280px 220px, 320px 240px;
  background-position: 16px 14px, 100px 48px, 10px 0;
}

.neo-sidebar,
.neo-main {
  position: relative;
  z-index: 1;
}

.neo-sidebar {
  border-right: 1px solid rgba(148, 163, 184, 0.14);
  background: linear-gradient(180deg, rgba(17, 21, 29, 0.96), rgba(25, 29, 39, 0.92));
  box-shadow: inset -1px 0 0 rgba(255, 255, 255, 0.03);
  transition: width 0.22s ease;
}

.neuedu-logo {
  padding: 28px 26px 24px;
  color: #f1f5f9;
  font-size: 28px;
  font-weight: 900;
  letter-spacing: 0;
  text-shadow: 0 0 18px rgba(255, 255, 255, 0.22);
}

.neo-sidebar.collapsed .neuedu-logo {
  padding-inline: 0;
  text-align: center;
}

.neo-nav {
  padding: 0 8px 18px;
}

.nav-group {
  margin-bottom: 12px;
}

.nav-group-title,
.nav-item {
  display: flex;
  align-items: center;
  gap: 8px;
}

.nav-group-title {
  width: 100%;
  min-height: 34px;
  padding: 0 10px;
  border: 0;
  background: transparent;
  color: #9da9b9;
  font-size: 14px;
  cursor: pointer;
}

.nav-group-title .fold {
  margin-left: auto;
  font-size: 12px;
  transition: transform 0.18s ease;
}

.nav-group-title .fold.folded {
  transform: rotate(-90deg);
}

.nav-item {
  position: relative;
  height: 34px;
  margin: 4px 0;
  padding: 0 10px 0 34px;
  border-radius: 6px;
  color: #aeb8c8;
  font-size: 13px;
}

.neo-sidebar.collapsed .nav-group-title,
.neo-sidebar.collapsed .nav-item {
  justify-content: center;
  padding: 0;
}

.neo-sidebar.collapsed .nav-item .el-icon {
  position: static;
}

.nav-item .el-icon {
  position: absolute;
  left: 12px;
}

.nav-item.active {
  color: #ffffff;
  background: linear-gradient(90deg, rgba(228, 236, 244, 0.32), rgba(228, 236, 244, 0.08));
  box-shadow:
    inset 0 0 0 1px rgba(255, 255, 255, 0.08),
    0 0 18px rgba(180, 210, 232, 0.12);
}

.nav-item.active::before {
  content: '';
  position: absolute;
  left: 0;
  top: 8px;
  width: 3px;
  height: 18px;
  border-radius: 2px;
  background: #f2f7ff;
  box-shadow: 0 0 12px rgba(226, 238, 255, 0.78);
}

.neo-main {
  min-width: 0;
}

.neo-topbar {
  display: flex;
  height: 108px;
  align-items: center;
  justify-content: space-between;
  gap: 18px;
  border-bottom: 1px solid rgba(148, 163, 184, 0.14);
  background: rgba(22, 27, 36, 0.72);
  backdrop-filter: blur(18px);
}

.title-zone h1 {
  margin: 0;
  color: #e9eef7;
  font-size: 20px;
  font-weight: 820;
  text-shadow: 0 0 14px rgba(255, 255, 255, 0.1);
}

.title-row {
  display: flex;
  align-items: center;
  gap: 12px;
}

.title-zone p {
  margin: 12px 0 0;
  color: #8f9aab;
  font-size: 13px;
}

.title-zone span {
  margin: 0 6px;
  color: #5f6c7d;
}

.top-actions {
  display: flex;
  align-items: center;
  gap: 10px;
}

.user-pill,
.icon-btn {
  border: 1px solid rgba(185, 199, 217, 0.18);
  background: linear-gradient(180deg, rgba(255, 255, 255, 0.13), rgba(255, 255, 255, 0.06));
  color: #dfe7f2;
  box-shadow: inset 0 1px 0 rgba(255, 255, 255, 0.12);
}

.user-pill {
  display: flex;
  height: 34px;
  align-items: center;
  gap: 8px;
  padding: 0 12px;
  border-radius: 8px;
}

.avatar {
  display: grid;
  width: 22px;
  height: 22px;
  place-items: center;
  border-radius: 50%;
  background: linear-gradient(135deg, #ecf2fb, #93a9c1);
  color: #202634;
  font-size: 12px;
  font-weight: 900;
}

.icon-btn {
  display: grid;
  width: 34px;
  height: 34px;
  place-items: center;
  border-radius: 8px;
  cursor: pointer;
}

.sidebar-toggle {
  width: 32px;
  height: 32px;
}

.neo-content {
  min-height: calc(100vh - 144px);
  padding: 0;
}

.neo-footer {
  display: flex;
  height: 36px;
  align-items: center;
  justify-content: flex-end;
  gap: 14px;
  padding: 0 18px;
  color: #8b98aa;
  font-size: 12px;
}

.verify-badge {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 5px 9px;
  border: 1px solid rgba(39, 199, 139, 0.24);
  border-radius: 999px;
  color: #b7f4d9;
  background: rgba(22, 163, 112, 0.1);
}

.notice-panel {
  color: #dfe8f4;
}

.notice-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 14px;
  padding-bottom: 12px;
  border-bottom: 1px solid rgba(148, 163, 184, 0.16);
}

.notice-head strong {
  font-size: 15px;
}

.notice-head button {
  border: 0;
  background: transparent;
  color: #60d8c3;
  font-size: 12px;
  cursor: pointer;
}

.notice-list {
  display: grid;
  gap: 8px;
  padding-top: 10px;
}

.notice-item {
  display: grid;
  grid-template-columns: 10px minmax(0, 1fr);
  gap: 10px;
  width: 100%;
  padding: 12px;
  border: 1px solid rgba(148, 163, 184, 0.14);
  border-radius: 8px;
  background: rgba(255, 255, 255, 0.04);
  color: inherit;
  text-align: left;
  cursor: pointer;
  transition:
    border-color 0.18s ease,
    background 0.18s ease,
    transform 0.18s ease;
}

.notice-item:hover {
  border-color: rgba(96, 216, 195, 0.42);
  background: rgba(96, 216, 195, 0.08);
  transform: translateY(-1px);
}

.notice-dot {
  width: 8px;
  height: 8px;
  margin-top: 5px;
  border-radius: 50%;
  background: #60a5fa;
  box-shadow: 0 0 14px rgba(96, 165, 250, 0.7);
}

.notice-dot.warn {
  background: #fb815f;
  box-shadow: 0 0 14px rgba(251, 129, 95, 0.7);
}

.notice-item strong,
.notice-item small {
  display: block;
}

.notice-item strong {
  color: #f4f8ff;
  font-size: 13px;
}

.notice-item small {
  margin-top: 5px;
  color: #94a3b8;
  font-size: 12px;
  line-height: 1.55;
}

.notice-empty {
  padding: 28px 12px 18px;
  color: #94a3b8;
  text-align: center;
}

.setting-card {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 18px;
  padding: 18px;
  border: 1px solid rgba(96, 216, 195, 0.22);
  border-radius: 8px;
  background:
    radial-gradient(circle at 82% 20%, rgba(96, 216, 195, 0.18), transparent 32%),
    rgba(14, 26, 39, 0.86);
}

.setting-card p,
.setting-card strong {
  display: block;
  margin: 0;
}

.setting-card p {
  color: #8fa2b7;
  font-size: 12px;
}

.setting-card strong {
  margin-top: 8px;
  color: #f2f7ff;
  font-size: 16px;
}

.setting-card .el-icon {
  width: 42px;
  height: 42px;
  border-radius: 8px;
  background: rgba(96, 216, 195, 0.14);
  color: #6ee7d0;
  font-size: 22px;
}

.setting-list {
  display: grid;
  gap: 12px;
  margin-top: 18px;
}

.setting-list label {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 14px;
  padding: 14px 0;
  border-bottom: 1px solid rgba(148, 163, 184, 0.14);
}

.setting-list strong,
.setting-list small {
  display: block;
}

.setting-list strong {
  color: #edf4ff;
  font-size: 14px;
}

.setting-list small {
  margin-top: 5px;
  color: #91a0b4;
  font-size: 12px;
  line-height: 1.5;
}

.system-meta {
  margin-top: 22px;
  padding: 16px;
  border: 1px solid rgba(148, 163, 184, 0.14);
  border-radius: 8px;
  background: rgba(255, 255, 255, 0.04);
}

.system-meta h3 {
  margin: 0 0 10px;
  color: #f3f7ff;
  font-size: 15px;
}

.system-meta p {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  margin: 0;
  padding: 9px 0;
  border-top: 1px solid rgba(148, 163, 184, 0.1);
}

.system-meta span {
  color: #91a0b4;
  font-size: 12px;
}

.system-meta strong {
  color: #dce8f7;
  font-size: 12px;
  text-align: right;
}

.setting-tip {
  display: flex;
  align-items: flex-start;
  gap: 8px;
  margin-top: 16px;
  padding: 12px;
  border: 1px solid rgba(251, 129, 95, 0.22);
  border-radius: 8px;
  background: rgba(251, 129, 95, 0.08);
  color: #ffd0c3;
  font-size: 12px;
  line-height: 1.6;
}

.neo-shell.light-mode {
  background:
    radial-gradient(circle at 48% 18%, rgba(31, 150, 132, 0.12), transparent 30%),
    radial-gradient(circle at 82% 78%, rgba(65, 92, 122, 0.12), transparent 34%),
    linear-gradient(135deg, #eef6f5 0%, #f8fbfb 52%, #e9f1f4 100%);
  color: #172033;
}

.neo-shell.light-mode::before {
  opacity: 0.18;
}

.neo-shell.light-mode .neo-sidebar {
  border-color: rgba(28, 53, 75, 0.12);
  background: linear-gradient(180deg, rgba(247, 251, 251, 0.96), rgba(228, 238, 241, 0.94));
}

.neo-shell.light-mode .neuedu-logo,
.neo-shell.light-mode .title-zone h1,
.neo-shell.light-mode .nav-item.active,
.neo-shell.light-mode .user-pill,
.neo-shell.light-mode .icon-btn {
  color: #122033;
}

.neo-shell.light-mode .nav-group-title,
.neo-shell.light-mode .nav-item,
.neo-shell.light-mode .title-zone p,
.neo-shell.light-mode .neo-footer {
  color: #64748b;
}

.neo-shell.light-mode .nav-item.active {
  background: linear-gradient(90deg, rgba(24, 147, 126, 0.16), rgba(24, 147, 126, 0.05));
  box-shadow: inset 0 0 0 1px rgba(24, 147, 126, 0.18);
}

.neo-shell.light-mode .nav-item.active::before {
  background: #14967e;
  box-shadow: 0 0 12px rgba(20, 150, 126, 0.45);
}

.neo-shell.light-mode .neo-topbar {
  border-color: rgba(28, 53, 75, 0.12);
  background: rgba(248, 251, 252, 0.78);
}

.neo-shell.light-mode .user-pill,
.neo-shell.light-mode .icon-btn {
  border-color: rgba(28, 53, 75, 0.14);
  background: rgba(255, 255, 255, 0.72);
  box-shadow: 0 12px 30px rgba(30, 64, 88, 0.08);
}

.neo-shell.light-mode .verify-badge {
  color: #0d7b67;
  background: rgba(22, 163, 112, 0.1);
}

:global(.neo-popover.el-popover) {
  border: 1px solid rgba(148, 163, 184, 0.18);
  border-radius: 8px;
  background:
    linear-gradient(180deg, rgba(25, 32, 44, 0.98), rgba(13, 22, 34, 0.98));
  box-shadow: 0 22px 55px rgba(0, 0, 0, 0.38);
}

:global(.neo-popover.el-popper .el-popper__arrow::before) {
  border-color: rgba(148, 163, 184, 0.18);
  background: #19202c;
}

:global(.neo-settings-drawer.el-drawer) {
  border-left: 1px solid rgba(148, 163, 184, 0.18);
  background:
    radial-gradient(circle at 85% 12%, rgba(96, 216, 195, 0.14), transparent 32%),
    linear-gradient(180deg, #151b25, #0e1621);
  color: #dce8f7;
}

:global(.neo-settings-drawer .el-drawer__header) {
  padding-bottom: 16px;
  margin-bottom: 0;
  border-bottom: 1px solid rgba(148, 163, 184, 0.14);
  color: #f3f7ff;
}

:global(.neo-settings-drawer .el-drawer__body) {
  padding-top: 18px;
}

@media (max-width: 900px) {
  .neo-sidebar {
    display: none;
  }

  .neo-topbar {
    height: auto;
    align-items: flex-start;
    flex-direction: column;
    padding: 16px;
  }
}
</style>
