<script setup>
import { computed, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Lock, User } from '@element-plus/icons-vue'
import { roleOptions, useUserStore } from '../../stores/user'
import { loginApi, registerApi } from '../../api/auth'

const router = useRouter()
const userStore = useUserStore()
const selectedRole = ref('ADMIN')
const registerVisible = ref(false)
const selected = computed(() => roleOptions.find((item) => item.role === selectedRole.value) || roleOptions[0])
const loginForm = reactive({
  username: 'admin',
  password: '123456',
})
const registerForm = reactive({
  username: '',
  password: '',
  confirmPassword: '',
  name: '',
  role: 'BREEDING',
  enterprise: '',
})

function selectRole(role) {
  selectedRole.value = role
  const next = roleOptions.find((item) => item.role === role) || roleOptions[0]
  loginForm.username = next.account || 'admin'
  loginForm.password = '123456'
}

async function login() {
  try {
    const response = await loginApi({
      username: loginForm.username,
      password: loginForm.password,
      role: selectedRole.value,
    })
    if (response?.data) {
      userStore.setLoginUser(response.data)
      ElMessage.success('登录成功')
      router.push(response.data.homePath)
      return
    }
    ElMessage.error(response?.message || '登录失败')
  } catch {
    ElMessage.warning('后端未启动，已进入前端演示身份')
    userStore.setRole(selectedRole.value)
    router.push(userStore.homePath)
  }
}

async function register() {
  if (!registerForm.username || !registerForm.name || !registerForm.enterprise) {
    ElMessage.warning('请完整填写注册信息')
    return
  }
  if (registerForm.password !== registerForm.confirmPassword) {
    ElMessage.warning('两次密码不一致')
    return
  }
  if (!/^(?=.*[A-Za-z])(?=.*\d).{6,}$/.test(registerForm.password)) {
    ElMessage.warning('密码至少 6 位，且包含字母和数字')
    return
  }
  try {
    const response = await registerApi(registerForm)
    if (response?.data) {
      userStore.setLoginUser(response.data)
      ElMessage.success('注册成功，已登录')
      router.push(response.data.homePath)
      return
    }
    ElMessage.error(response?.message || '注册失败')
  } catch {
    ElMessage.error('后端未启动，暂无法注册')
  }
}
</script>

<template>
  <main class="login-page">
    <section class="login-showcase">
      <div class="brand-row">
        <span class="brand-logo">N</span>
        <div>
          <strong>Neuedu NFTS</strong>
          <small>Meat Food Traceability System</small>
        </div>
      </div>

      <div class="showcase-copy">
        <p class="login-kicker">ROLE BASED CONSOLE</p>
        <h1>一套入口，分角色进入各自环节</h1>
        <p>
          管理员维护企业与全局数据；养殖、屠宰、批发、零售企业只进入自己负责的批次页面，消费者无需登录，仅通过溯源码查询。
        </p>
      </div>

      <div class="login-network">
        <span>养殖</span>
        <span>屠宰</span>
        <span>批发</span>
        <span>零售</span>
        <span>溯源</span>
      </div>
    </section>

    <section class="login-panel">
      <div class="panel-inner">
        <p class="login-kicker">LOGIN</p>
        <h2>选择登录身份</h2>
        <p class="panel-desc">演示版使用角色卡片切换身份，后端接入后由账号密码返回真实角色权限。</p>

        <div class="role-cards">
          <button
            v-for="item in roleOptions"
            :key="item.role"
            type="button"
            :class="{ active: selectedRole === item.role }"
            @click="selectRole(item.role)"
          >
            <strong>{{ item.label }}</strong>
            <span>{{ item.enterprise }}</span>
          </button>
        </div>

        <el-form label-position="top" size="large">
          <el-form-item label="账号">
            <el-input v-model="loginForm.username" :prefix-icon="User" />
          </el-form-item>
          <el-form-item label="密码">
            <el-input v-model="loginForm.password" :prefix-icon="Lock" show-password />
          </el-form-item>
          <button class="login-btn" type="button" @click="login">进入 {{ selected.label }} 工作区</button>
        </el-form>

        <div class="login-links">
          <button type="button" @click="registerVisible = true">注册企业账号</button>
          <router-link to="/trace-query">消费者溯源码查询</router-link>
        </div>
      </div>
    </section>

    <el-dialog v-model="registerVisible" title="注册企业账号" width="560px" class="login-dialog">
      <el-form label-position="top">
        <el-form-item label="账号">
          <el-input v-model="registerForm.username" placeholder="请输入登录账号" />
        </el-form-item>
        <div class="register-grid">
          <el-form-item label="姓名">
            <el-input v-model="registerForm.name" placeholder="如：王经理" />
          </el-form-item>
          <el-form-item label="角色">
            <el-select v-model="registerForm.role">
              <el-option
                v-for="item in roleOptions.filter((role) => role.role !== 'ADMIN')"
                :key="item.role"
                :label="item.label"
                :value="item.role"
              />
            </el-select>
          </el-form-item>
        </div>
        <el-form-item label="企业名称">
          <el-input v-model="registerForm.enterprise" placeholder="请输入企业名称" />
        </el-form-item>
        <div class="register-grid">
          <el-form-item label="密码">
            <el-input v-model="registerForm.password" show-password placeholder="至少 6 位，含字母和数字" />
          </el-form-item>
          <el-form-item label="确认密码">
            <el-input v-model="registerForm.confirmPassword" show-password placeholder="再次输入密码" />
          </el-form-item>
        </div>
      </el-form>
      <template #footer>
        <button class="dialog-secondary" type="button" @click="registerVisible = false">取消</button>
        <button class="dialog-primary" type="button" @click="register">注册并登录</button>
      </template>
    </el-dialog>
  </main>
</template>

<style scoped>
.login-page {
  display: grid;
  min-height: 100vh;
  grid-template-columns: minmax(0, 1.08fr) minmax(460px, 0.72fr);
  background:
    radial-gradient(circle at 20% 12%, rgba(115, 223, 195, 0.16), transparent 28%),
    radial-gradient(circle at 80% 72%, rgba(122, 162, 255, 0.12), transparent 32%),
    linear-gradient(135deg, #111720 0%, #1b202b 52%, #121821 100%);
  color: #dbe4ef;
}

.login-showcase {
  position: relative;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  padding: 42px 54px;
  overflow: hidden;
}

.login-showcase::before {
  content: '';
  position: absolute;
  inset: 0;
  opacity: 0.46;
  background:
    linear-gradient(135deg, transparent 0 45%, rgba(95, 123, 147, 0.18) 45.4% 46%, transparent 46.4%),
    radial-gradient(circle, rgba(130, 152, 174, 0.3) 0 2px, transparent 3px);
  background-size: 280px 220px, 150px 120px;
  pointer-events: none;
}

.brand-row,
.showcase-copy,
.login-network {
  position: relative;
  z-index: 1;
}

.brand-row {
  display: flex;
  align-items: center;
  gap: 12px;
}

.brand-logo {
  display: grid;
  width: 44px;
  height: 44px;
  place-items: center;
  border-radius: 10px;
  background: linear-gradient(135deg, #73dfc3, #188e70);
  color: #07131d;
  font-weight: 900;
}

.brand-row strong,
.brand-row small {
  display: block;
}

.brand-row strong {
  color: #f1f5f9;
  font-size: 18px;
}

.brand-row small {
  margin-top: 2px;
  color: #8fa0b4;
}

.showcase-copy {
  max-width: 760px;
}

.login-kicker {
  margin: 0 0 12px;
  color: #73dfc3;
  font-size: 12px;
  font-weight: 850;
  letter-spacing: 0.1em;
}

.showcase-copy h1 {
  margin: 0;
  color: #f4f7fb;
  font-size: 56px;
  line-height: 1.1;
}

.showcase-copy p:not(.login-kicker) {
  max-width: 660px;
  margin: 20px 0 0;
  color: #a6b5c8;
  font-size: 16px;
  line-height: 1.9;
}

.login-network {
  display: grid;
  grid-template-columns: repeat(5, minmax(0, 1fr));
  gap: 12px;
}

.login-network span {
  padding: 16px 10px;
  border: 1px solid rgba(153, 169, 189, 0.18);
  border-radius: 10px;
  background: rgba(255, 255, 255, 0.05);
  color: #b9c7d8;
  text-align: center;
  font-weight: 800;
}

.login-panel {
  display: grid;
  place-items: center;
  padding: 36px;
}

.panel-inner {
  width: min(100%, 460px);
  padding: 30px;
  border: 1px solid rgba(153, 169, 189, 0.2);
  border-radius: 14px;
  background: rgba(20, 25, 34, 0.78);
  box-shadow:
    inset 0 1px 0 rgba(255, 255, 255, 0.06),
    0 28px 80px rgba(0, 0, 0, 0.34);
  backdrop-filter: blur(18px);
}

.panel-inner h2 {
  margin: 0;
  color: #f4f7fb;
  font-size: 30px;
}

.panel-desc {
  margin: 10px 0 22px;
  color: #8fa0b4;
  line-height: 1.7;
}

.role-cards {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 10px;
  margin-bottom: 20px;
}

.role-cards button {
  min-height: 72px;
  padding: 12px;
  border: 1px solid rgba(148, 163, 184, 0.22);
  border-radius: 10px;
  background: rgba(255, 255, 255, 0.05);
  color: #c9d4e3;
  text-align: left;
  cursor: pointer;
}

.role-cards button.active {
  border-color: rgba(115, 223, 195, 0.62);
  background: linear-gradient(135deg, rgba(115, 223, 195, 0.18), rgba(122, 162, 255, 0.1));
  box-shadow: 0 0 0 3px rgba(115, 223, 195, 0.08);
}

.role-cards strong,
.role-cards span {
  display: block;
}

.role-cards strong {
  color: #f1f5f9;
}

.role-cards span {
  margin-top: 5px;
  color: #8fa0b4;
  font-size: 12px;
  line-height: 1.4;
}

.login-btn {
  width: 100%;
  height: 44px;
  border: 0;
  border-radius: 10px;
  background: linear-gradient(135deg, #73dfc3, #188e70);
  color: #07131d;
  font-weight: 900;
  cursor: pointer;
}

.login-links {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 16px;
  margin-top: 18px;
}

.login-links a,
.login-links button {
  border: 0;
  background: transparent;
  color: #73dfc3;
  font-weight: 800;
  cursor: pointer;
}

:deep(.el-form-item__label) {
  color: #c9d4e3;
}

:deep(.el-input__wrapper) {
  border: 1px solid rgba(148, 163, 184, 0.24);
  background: rgba(8, 13, 21, 0.72);
  box-shadow: inset 0 0 0 1px rgba(255, 255, 255, 0.02);
}

:deep(.el-input__inner) {
  color: #eef5ff;
}

:deep(.el-input__inner::placeholder) {
  color: #6f7f92;
}

:deep(.el-input__prefix),
:deep(.el-input__suffix) {
  color: #8fa0b4;
}

.register-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 14px;
}

:deep(.login-dialog .el-dialog) {
  border: 1px solid rgba(148, 163, 184, 0.22);
  background: #171d28;
}

:deep(.login-dialog .el-dialog__title),
:deep(.login-dialog .el-form-item__label) {
  color: #edf3fb;
}

.dialog-primary,
.dialog-secondary {
  height: 38px;
  padding: 0 16px;
  border-radius: 8px;
  font-weight: 850;
  cursor: pointer;
}

.dialog-primary {
  border: 0;
  background: linear-gradient(135deg, #73dfc3, #188e70);
  color: #07131d;
}

.dialog-secondary {
  border: 1px solid rgba(148, 163, 184, 0.28);
  background: rgba(15, 20, 28, 0.72);
  color: #c9d4e3;
}

@media (max-width: 980px) {
  .login-page {
    grid-template-columns: 1fr;
  }

  .login-showcase {
    min-height: 52vh;
    padding: 32px 24px;
  }

  .showcase-copy h1 {
    font-size: 38px;
  }
}
</style>
