<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Connection, Plus, Search, View } from '@element-plus/icons-vue'
import { createTraceCode, deleteTraceCode, listTraceCodes } from '../../api/trace'
import { traceList } from '../../data/mock'

const router = useRouter()
const rows = ref([])
const keyword = ref('')
const dialogVisible = ref(false)
const loading = ref(false)
const form = reactive({
  product: '',
  retailBatch: '',
  shop: '',
})

const filteredRows = computed(() => {
  const key = keyword.value.trim().toLowerCase()
  if (!key) return rows.value
  return rows.value.filter((row) =>
    [row.code, row.product, row.retailBatch, row.shop, row.status].some((value) =>
      String(value || '').toLowerCase().includes(key),
    ),
  )
})

const traceStats = computed(() => [
  { label: '已生成', value: rows.value.length, text: '零售批次生成后开放查询', icon: Connection, tone: '#73dfc3' },
  { label: '公开查询', value: '免登录', text: '消费者只查看，不修改', icon: View, tone: '#7aa2ff' },
])

onMounted(loadTraceCodes)

async function loadTraceCodes() {
  loading.value = true
  try {
    const response = await listTraceCodes()
    ensureSuccess(response, '溯源码加载失败')
    rows.value = response.data || []
  } catch {
    rows.value = traceList.map((item) => ({ ...item }))
    ElMessage.warning('后端暂不可用，当前显示本地演示数据')
  } finally {
    loading.value = false
  }
}

function openCreateDialog() {
  form.product = '精品牛肉'
  form.retailBatch = 'LS20260704002'
  form.shop = '万家生鲜超市学院路店'
  dialogVisible.value = true
}

async function submitTraceCode() {
  if (!form.product || !form.retailBatch || !form.shop) {
    ElMessage.warning('请完整填写产品、零售批号和门店')
    return
  }
  try {
    const response = await createTraceCode(form)
    ensureSuccess(response, '生成失败')
    ElMessage.success('溯源码已生成')
    dialogVisible.value = false
    await loadTraceCodes()
  } catch (error) {
    ElMessage.error(error.message || '生成失败')
  }
}

async function voidTraceCode(row) {
  try {
    await ElMessageBox.confirm(`确定作废溯源码 ${row.code} 吗？`, '作废确认', {
      confirmButtonText: '作废',
      cancelButtonText: '取消',
      type: 'warning',
    })
    const response = await deleteTraceCode(row.code)
    ensureSuccess(response, '作废失败')
    rows.value = rows.value.filter((item) => item.code !== row.code)
    ElMessage.success('溯源码已作废')
  } catch (error) {
    if (error !== 'cancel') ElMessage.error(error.message || '作废失败')
  }
}

function ensureSuccess(response, fallbackMessage) {
  if (response?.code !== 200) {
    throw new Error(response?.message || fallbackMessage)
  }
  return response.data
}
</script>

<template>
  <div class="neo-page">
    <section class="neo-page-hero">
      <div>
        <p class="neo-kicker">TRACE CODE</p>
        <h1 class="neo-title">溯源码管理</h1>
        <p class="neo-desc">
          溯源码绑定最终零售批次，再沿零售、批发、屠宰、养殖逐级回查完整链路。消费者端无需账号。
        </p>
      </div>
      <button class="neo-primary-btn" type="button" @click="openCreateDialog">
        <el-icon><Plus /></el-icon>
        生成溯源码
      </button>
    </section>

    <section class="neo-stat-grid compact">
      <article v-for="item in traceStats" :key="item.label" class="neo-mini-card" :style="{ '--tone': item.tone }">
        <div class="card-icon"><el-icon><component :is="item.icon" /></el-icon></div>
        <div>
          <span>{{ item.label }}</span>
          <strong>{{ item.value }}</strong>
          <small>{{ item.text }}</small>
        </div>
      </article>
    </section>

    <section class="neo-panel">
      <div class="neo-toolbar">
        <div>
          <h2 class="neo-panel-title">溯源码列表</h2>
          <p class="neo-panel-note">零售批次生成溯源码后，即可在公开查询页展示完整流通过程。</p>
        </div>
        <div class="toolbar-actions">
          <label class="neo-search">
            <el-icon><Search /></el-icon>
            <input v-model="keyword" placeholder="搜索溯源码、零售批号、产品名称" />
          </label>
          <router-link to="/trace-query" class="neo-secondary-btn">打开公开查询页</router-link>
        </div>
      </div>

      <table v-loading="loading" class="neo-table">
        <thead>
          <tr>
            <th>溯源码</th>
            <th>产品名称</th>
            <th>零售批号</th>
            <th>销售门店</th>
            <th>生成时间</th>
            <th>状态</th>
            <th>操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="row in filteredRows" :key="row.code">
            <td>{{ row.code }}</td>
            <td>{{ row.product }}</td>
            <td>{{ row.retailBatch }}</td>
            <td>{{ row.shop }}</td>
            <td>{{ row.createdAt }}</td>
            <td><span class="neo-status success">{{ row.status }}</span></td>
            <td>
              <button class="neo-link-btn" type="button" @click="router.push('/trace-query')">查看链路</button>
              <button class="neo-link-btn danger" type="button" @click="voidTraceCode(row)">作废</button>
            </td>
          </tr>
          <tr v-if="!filteredRows.length">
            <td class="empty-cell" colspan="7">暂无溯源码数据</td>
          </tr>
        </tbody>
      </table>
    </section>

    <el-dialog v-model="dialogVisible" title="生成溯源码" width="560px" class="neo-dialog">
      <el-form label-position="top">
        <el-form-item label="产品名称">
          <el-input v-model="form.product" />
        </el-form-item>
        <el-form-item label="零售批号">
          <el-input v-model="form.retailBatch" />
        </el-form-item>
        <el-form-item label="销售门店">
          <el-input v-model="form.shop" />
        </el-form-item>
      </el-form>
      <template #footer>
        <button class="neo-secondary-btn" type="button" @click="dialogVisible = false">取消</button>
        <button class="neo-primary-btn" type="button" @click="submitTraceCode">生成</button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.toolbar-actions {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  justify-content: flex-end;
}

.neo-stat-grid.compact {
  grid-template-columns: repeat(2, minmax(0, 1fr));
}

.neo-search input {
  width: 240px;
  border: 0;
  outline: 0;
  color: #dbe7f5;
  background: transparent;
}

.empty-cell {
  padding: 28px 12px;
  color: #8fa0b4;
  text-align: center;
}

.neo-table th:nth-child(1),
.neo-table td:nth-child(1) {
  width: 20%;
}

.neo-table th:nth-child(4),
.neo-table td:nth-child(4) {
  width: 22%;
}

.neo-table th:nth-child(7),
.neo-table td:nth-child(7) {
  width: 150px;
}

@media (max-width: 900px) {
  .neo-stat-grid.compact {
    grid-template-columns: 1fr;
  }
}
</style>
