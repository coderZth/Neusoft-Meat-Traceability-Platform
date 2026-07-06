<script setup>
import { ref } from 'vue'
import { ElMessage } from 'element-plus'
import { Moon, Search, Setting, Sunny } from '@element-plus/icons-vue'
import { getTraceDetail } from '../../api/trace'

const traceCode = ref('NFTS-20260704-0001')
const searched = ref(false)
const loading = ref(false)
const traceResult = ref(null)
const errorText = ref('')
const publicDarkMode = ref(localStorage.getItem('nfts_public_dark_mode') !== 'false')

function togglePublicTheme() {
  publicDarkMode.value = !publicDarkMode.value
  localStorage.setItem('nfts_public_dark_mode', String(publicDarkMode.value))
}

async function searchTrace() {
  const code = traceCode.value.trim()
  if (!code) {
    ElMessage.warning('请输入溯源码')
    return
  }
  loading.value = true
  searched.value = true
  errorText.value = ''
  try {
    const response = await getTraceDetail(code)
    if (response?.code !== 200 || !response.data) {
      traceResult.value = null
      errorText.value = response?.message || '未查询到该溯源码'
      return
    }
    traceResult.value = response.data
  } catch {
    traceResult.value = null
    errorText.value = '查询失败，请确认后端服务是否正常'
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <main class="trace-page" :class="{ 'is-dark': publicDarkMode }">
    <header class="trace-header">
      <nav class="public-nav">
        <div class="public-brand">
          <span class="brand-dot">N</span>
          <span>NFTS 食品安全溯源</span>
        </div>
        <div class="nav-actions">
          <button class="ghost-action" type="button" @click="togglePublicTheme">
            <el-icon><component :is="publicDarkMode ? Sunny : Moon" /></el-icon>
            {{ publicDarkMode ? '浅色模式' : '深色模式' }}
          </button>
          <router-link to="/dashboard" class="ghost-action">
            <el-icon><Setting /></el-icon>
            管理入口
          </router-link>
        </div>
      </nav>
      <div class="trace-title">
        <p class="eyebrow">PUBLIC TRACE QUERY</p>
        <h1><span>一枚溯源码</span> 看清肉类食品全链路</h1>
        <p>消费者无需注册登录，输入零售商提供的溯源码，即可查看养殖、屠宰、冷链批发、门店上架的完整记录。</p>
      </div>
      <div class="query-box surface">
        <el-input
          v-model="traceCode"
          size="large"
          placeholder="请输入溯源码"
          :prefix-icon="Search"
          @keyup.enter="searchTrace"
        />
        <button class="trace-submit" type="button" :disabled="loading" @click="searchTrace">
          {{ loading ? '查询中' : '查询溯源' }}
        </button>
      </div>
    </header>

    <section v-if="searched && traceResult" class="result-wrap">
      <div class="product-summary surface">
        <div class="product-left">
          <p class="eyebrow">TRACE RESULT</p>
          <h2>{{ traceResult.product }}</h2>
          <p class="code">{{ traceResult.code }}</p>
          <el-tag type="success" effect="dark">检疫合格</el-tag>
        </div>
        <div class="summary-grid">
          <div>
            <span>销售门店</span>
            <strong>{{ traceResult.summary.retail }}</strong>
          </div>
          <div>
            <span>销售价格</span>
            <strong>{{ traceResult.summary.price }}</strong>
          </div>
          <div>
            <span>保质期</span>
            <strong>{{ traceResult.summary.shelfLife }}</strong>
          </div>
          <div>
            <span>检测结论</span>
            <strong class="status-pass">{{ traceResult.summary.result }}</strong>
          </div>
        </div>
      </div>

      <div class="trace-chain surface">
        <h2 class="section-title">全流程溯源链路</h2>
        <el-timeline>
          <el-timeline-item
            v-for="item in traceResult.timeline"
            :key="item.batch"
            :timestamp="item.time"
            type="success"
          >
            <article class="timeline-card">
              <div>
                <el-tag effect="plain">{{ item.stage }}</el-tag>
                <h3>{{ item.company }}</h3>
                <p>{{ item.info }}</p>
              </div>
              <strong>{{ item.batch }}</strong>
            </article>
          </el-timeline-item>
        </el-timeline>
      </div>
    </section>

    <section v-else-if="searched && !loading" class="result-wrap">
      <div class="empty-result surface">
        <p class="eyebrow">TRACE RESULT</p>
        <h2>未查询到溯源记录</h2>
        <p>{{ errorText || '请核对零售商提供的溯源码后重新查询。' }}</p>
      </div>
    </section>
  </main>
</template>

<style scoped>
.trace-page {
  min-height: 100vh;
  background:
    radial-gradient(circle at 78% 18%, rgba(120, 211, 196, 0.18), transparent 30%),
    linear-gradient(180deg, #f5faf8 0%, #eef6f4 44%, #f8fbfa 100%);
}

.trace-header {
  min-height: 540px;
  padding: 24px 28px 54px;
  background:
    linear-gradient(100deg, rgba(244, 251, 249, 0.94), rgba(228, 246, 243, 0.82), rgba(209, 236, 235, 0.68)),
    url('/src/assets/trace-hero.png') center/cover;
  color: #102235;
}

.public-nav {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 18px;
  max-width: 1180px;
  margin: 0 auto;
}

.public-brand,
.nav-actions,
.ghost-action {
  display: inline-flex;
  align-items: center;
}

.public-brand {
  gap: 10px;
  font-weight: 700;
}

.brand-dot {
  display: grid;
  width: 34px;
  height: 34px;
  place-items: center;
  border-radius: 8px;
  background: #14a04b;
  color: #ffffff;
}

.nav-actions {
  gap: 10px;
}

.ghost-action {
  gap: 6px;
  padding: 9px 11px;
  border: 1px solid rgba(29, 78, 91, 0.16);
  border-radius: 8px;
  background: rgba(255, 255, 255, 0.7);
  color: #1b4050;
  box-shadow: 0 10px 30px rgba(23, 67, 78, 0.08);
  cursor: pointer;
}

.trace-title {
  max-width: 920px;
  margin: 92px auto 30px;
  text-align: left;
}

.trace-title h1 {
  margin: 0;
  max-width: 760px;
  color: #102235;
  font-size: 56px;
  line-height: 1.18;
}

.trace-title h1 span {
  color: #118c78;
}

.trace-title p:not(.eyebrow) {
  margin: 18px 0 0;
  max-width: 720px;
  color: #536879;
  font-size: 17px;
  line-height: 1.7;
}

.query-box {
  display: grid;
  grid-template-columns: minmax(0, 1fr) 136px;
  gap: 12px;
  max-width: 720px;
  margin: 0 auto 0 calc((100% - min(1180px, calc(100% - 56px))) / 2);
  padding: 14px;
  border: 1px solid rgba(38, 89, 97, 0.12);
  background: rgba(255, 255, 255, 0.82);
  box-shadow: 0 22px 50px rgba(30, 88, 96, 0.14);
  backdrop-filter: blur(10px);
}

.trace-submit {
  border: 0;
  border-radius: 8px;
  background: linear-gradient(135deg, #5edec4, #138f78);
  color: #06211d;
  font-weight: 900;
  cursor: pointer;
  box-shadow: 0 12px 24px rgba(19, 143, 120, 0.22);
}

.trace-submit:disabled {
  cursor: wait;
  opacity: 0.72;
}

:deep(.query-box .el-input__wrapper) {
  border: 1px solid #dbe7e6;
  background: rgba(255, 255, 255, 0.86);
  box-shadow: none;
}

.result-wrap {
  max-width: 1180px;
  margin: -34px auto 0;
  padding: 0 24px 42px;
}

.product-summary {
  display: grid;
  grid-template-columns: minmax(260px, 0.72fr) minmax(0, 1.28fr);
  gap: 24px;
  padding: 28px;
}

.product-left {
  display: flex;
  align-items: flex-start;
  flex-direction: column;
}

.product-summary h2 {
  margin: 0;
  color: #142033;
  font-size: 38px;
}

.code {
  margin: 12px 0 18px;
  color: #0f766e;
  font-size: 20px;
  font-weight: 800;
}

.summary-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 12px;
}

.summary-grid div {
  min-height: 112px;
  padding: 18px;
  border: 1px solid #dfe7ec;
  border-radius: 8px;
  background: #f8fbfb;
}

.summary-grid span,
.summary-grid strong {
  display: block;
}

.summary-grid span {
  color: #64748b;
  font-size: 13px;
}

.summary-grid strong {
  margin-top: 10px;
  color: #172033;
  font-size: 18px;
}

.trace-chain {
  margin-top: 16px;
  padding: 28px;
}

.empty-result {
  padding: 34px;
}

.empty-result h2 {
  margin: 0;
  color: #142033;
  font-size: 28px;
}

.empty-result p:not(.eyebrow) {
  margin: 12px 0 0;
  color: #64748b;
}

.timeline-card {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  padding: 18px;
  border: 1px solid #dfe7ec;
  border-radius: 8px;
  background: #ffffff;
}

.timeline-card h3 {
  margin: 10px 0 6px;
  color: #142033;
}

.timeline-card p {
  margin: 0;
  color: #64748b;
}

.timeline-card strong {
  color: #0f766e;
}

.trace-page.is-dark {
  background: #07131d;
}

.trace-page.is-dark .ghost-action {
  border-color: rgba(255, 255, 255, 0.24);
  background: rgba(255, 255, 255, 0.1);
  color: #edfafa;
}

.trace-page.is-dark .trace-header {
  background:
    linear-gradient(100deg, rgba(3, 13, 23, 0.88), rgba(12, 54, 61, 0.7), rgba(3, 13, 23, 0.78)),
    url('/src/assets/trace-hero.png') center/cover;
  color: #ffffff;
}

.trace-page.is-dark .trace-title h1 {
  color: #ffffff;
}

.trace-page.is-dark .trace-title h1 span {
  color: #8ee5d8;
}

.trace-page.is-dark .trace-title p:not(.eyebrow) {
  color: #d8edf0;
}

.trace-page.is-dark .query-box {
  border-color: rgba(148, 163, 184, 0.16);
  background: rgba(9, 22, 35, 0.72);
}

.trace-page.is-dark :deep(.query-box .el-input__wrapper) {
  border-color: rgba(148, 163, 184, 0.22);
  background: rgba(3, 13, 23, 0.62);
}

.trace-page.is-dark .summary-grid div,
.trace-page.is-dark .timeline-card,
.trace-page.is-dark .empty-result {
  border-color: rgba(148, 163, 184, 0.2);
  background: rgba(9, 22, 35, 0.72);
}

.trace-page.is-dark .product-summary h2,
.trace-page.is-dark .summary-grid strong,
.trace-page.is-dark .timeline-card h3,
.trace-page.is-dark .empty-result h2 {
  color: #edf6ff;
}

.trace-page.is-dark .summary-grid span,
.trace-page.is-dark .timeline-card p,
.trace-page.is-dark .empty-result p:not(.eyebrow) {
  color: #9db0c3;
}

@media (max-width: 820px) {
  .query-box,
  .product-summary,
  .summary-grid {
    grid-template-columns: 1fr;
  }

  .trace-title h1 {
    font-size: 32px;
  }

  .public-nav,
  .nav-actions {
    align-items: flex-start;
    flex-direction: column;
  }

  .query-box {
    margin: 0 auto;
  }

  .timeline-card {
    align-items: flex-start;
    flex-direction: column;
  }
}
</style>
