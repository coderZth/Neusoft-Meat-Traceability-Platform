<script setup>
import { computed, reactive, ref, watch } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  Calendar,
  DataAnalysis,
  Download,
  Link,
  Plus,
  Search,
  Upload,
} from '@element-plus/icons-vue'
import { createBatch, deleteBatch, importBatches, listBatches, updateBatch } from '../../api/batches'
import { batchConfig } from '../../data/mock'
import { useUserStore } from '../../stores/user'

const route = useRoute()
const userStore = useUserStore()
const config = computed(() => batchConfig[route.meta.batchType] || batchConfig.breeding)
const batchType = computed(() => route.meta.batchType || 'breeding')

const rows = ref([])
const upstreamRows = ref([])
const searchKeyword = ref('')
const addDialogVisible = ref(false)
const importDialogVisible = ref(false)
const detailDialogVisible = ref(false)
const editingCode = ref('')
const selectedRow = ref(null)
const fileInputRef = ref(null)
const importPreview = ref([])
const loading = ref(false)

const form = reactive({
  code: '',
  upstreamCode: '',
  enterprise: '',
  product: '',
  date: '',
  quantity: '',
  check: '',
  next: '',
})

const upstreamTypeMap = {
  slaughter: 'breeding',
  wholesale: 'slaughter',
  retail: 'wholesale',
}

const upstreamLabel = computed(() => {
  const labelMap = {
    slaughter: '关联养殖批号',
    wholesale: '关联屠宰批号',
    retail: '关联批发批号',
  }
  return labelMap[batchType.value] || ''
})

const hasUpstream = computed(() => Boolean(upstreamTypeMap[batchType.value]))
const upstreamOptions = computed(() => upstreamRows.value.map((item) => item.code))

const nextStepName = computed(() => {
  const stepMap = {
    breeding: '屠宰',
    slaughter: '批发',
    wholesale: '零售',
    retail: '生成',
  }
  return stepMap[batchType.value] || '处理'
})

const filteredRows = computed(() => {
  const keyword = searchKeyword.value.trim().toLowerCase()
  if (!keyword) return rows.value
  return rows.value.filter((row) =>
    [row.code, row.upstreamCode, row.enterprise, row.product, row.date, row.quantity, row.check, row.next]
      .filter(Boolean)
      .some((value) => String(value).toLowerCase().includes(keyword)),
  )
})

const stats = computed(() => {
  const pendingCount = rows.value.filter((row) => row.next?.includes('待')).length
  return [
    { label: '当前批次', value: rows.value.length, note: `${rows.value.length} 个批次`, icon: DataAnalysis, tone: '#73dfc3' },
    { label: '本环节状态', value: config.value.stage, note: '按角色维护本环节数据', icon: Link, tone: '#7aa2ff' },
    { label: '今日更新', value: rows.value.filter((row) => row.date?.includes('2026-07-04')).length || rows.value.length, note: '导入与手工新增均计入', icon: Calendar, tone: '#ef835f' },
    { label: '待处理', value: pendingCount, note: '待确认或待生成', icon: Upload, tone: '#f0c36a' },
  ]
})

watch(
  batchType,
  async () => {
    await loadPageData()
  },
  { immediate: true },
)

async function loadPageData() {
  loading.value = true
  searchKeyword.value = ''
  resetForm()
  try {
    const result = await listBatches(batchType.value)
    rows.value = result.data || []
    if (hasUpstream.value) {
      const upstreamResult = await listBatches(upstreamTypeMap[batchType.value])
      upstreamRows.value = upstreamResult.data || []
    } else {
      upstreamRows.value = []
    }
  } catch {
    rows.value = config.value.rows.map((row) => ({ type: batchType.value, upstreamCode: '', ...row }))
    upstreamRows.value = []
    ElMessage.warning('后端暂不可用，当前显示本地演示数据')
  } finally {
    loading.value = false
  }
}

function resetForm(row = null) {
  form.code = row?.code || ''
  form.upstreamCode = row?.upstreamCode || ''
  form.enterprise = row?.enterprise || defaultEnterprise()
  form.product = row?.product || ''
  form.date = row?.date || ''
  form.quantity = row?.quantity || ''
  form.check = row?.check || (batchType.value === 'wholesale' ? '0-4℃' : '合格')
  form.next = row?.next || (batchType.value === 'retail' ? '待生成' : `待${nextStepName.value}`)
}

function openAddDialog() {
  editingCode.value = ''
  resetForm()
  addDialogVisible.value = true
}

function openEditDialog(row) {
  editingCode.value = row.code
  resetForm(row)
  addDialogVisible.value = true
}

async function submitBatch() {
  const payload = normalizeBatch(form)
  if (!payload.code || !payload.enterprise || !payload.product) {
    ElMessage.warning('请至少填写批号、企业名称和产品名称')
    return
  }
  try {
    let response
    if (editingCode.value) {
      response = await updateBatch(batchType.value, editingCode.value, payload)
      ensureSuccess(response, '批次更新失败')
      ElMessage.success('批次已更新')
    } else {
      response = await createBatch(batchType.value, payload)
      ensureSuccess(response, '批次新增失败')
      ElMessage.success('批次已新增')
    }
    addDialogVisible.value = false
    await loadPageData()
  } catch (error) {
    ElMessage.error(error.message || '保存失败，请检查后端服务或数据是否重复')
  }
}

function viewDetail(row) {
  selectedRow.value = row
  detailDialogVisible.value = true
}

async function voidBatch(row) {
  try {
    await ElMessageBox.confirm(`确定作废批次 ${row.code} 吗？`, '作废确认', {
      confirmButtonText: '作废',
      cancelButtonText: '取消',
      type: 'warning',
    })
    const response = await deleteBatch(batchType.value, row.code)
    ensureSuccess(response, '批次作废失败')
    rows.value = rows.value.filter((item) => item.code !== row.code)
    ElMessage.success('批次已作废')
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error(error.message || '作废失败，请稍后重试')
    }
  }
}

function normalizeBatch(source) {
  return {
    code: source.code || generateCode(),
    upstreamCode: hasUpstream.value ? source.upstreamCode || upstreamOptions.value[0] || '' : '',
    enterprise: source.enterprise || defaultEnterprise(),
    product: source.product || '冷鲜猪肉',
    date: source.date || new Date().toISOString().slice(0, 10),
    quantity: source.quantity || '100 kg',
    check: source.check || '合格',
    next: source.next || `待${nextStepName.value}`,
  }
}

function defaultEnterprise() {
  if (userStore.user.role === 'ADMIN') {
    return rows.value[0]?.enterprise || config.value.rows[0]?.enterprise || '当前企业'
  }
  return userStore.user.enterprise || rows.value[0]?.enterprise || config.value.rows[0]?.enterprise || '当前企业'
}

function generateCode() {
  const prefixMap = {
    breeding: 'YZ',
    slaughter: 'TZ',
    wholesale: 'PF',
    retail: 'LS',
  }
  const stamp = new Date().toISOString().slice(0, 10).replaceAll('-', '')
  const tail = String(Date.now()).slice(-4)
  return `${prefixMap[batchType.value] || 'PC'}${stamp}${tail}`
}

function openFilePicker() {
  fileInputRef.value?.click()
}

function handleFileChange(event) {
  const file = event.target.files?.[0]
  if (!file) return
  const reader = new FileReader()
  reader.onload = () => {
    try {
      importPreview.value = parseImportText(String(reader.result || ''))
      ElMessage.success(`已解析 ${importPreview.value.length} 条数据`)
    } catch (error) {
      ElMessage.error(error.message || '文件解析失败')
    } finally {
      event.target.value = ''
    }
  }
  reader.readAsText(file)
}

function parseImportText(text) {
  const trimmed = text.trim()
  if (!trimmed) throw new Error('文件内容为空')
  if (trimmed.startsWith('[')) {
    const data = JSON.parse(trimmed)
    return data.map(normalizeImportedRow)
  }
  const lines = trimmed.split(/\r?\n/).filter(Boolean)
  const headers = lines[0].split(',').map((item) => item.trim())
  return lines.slice(1).map((line) => {
    const values = line.split(',').map((item) => item.trim())
    const row = Object.fromEntries(headers.map((header, index) => [header, values[index] || '']))
    return normalizeImportedRow(row)
  })
}

function normalizeImportedRow(row) {
  return normalizeBatch({
    code: row.code || row.batchCode || row['批号'] || row[config.value.codeLabel],
    upstreamCode: row.upstreamCode || row['上游批号'] || '',
    enterprise: row.enterprise || row['企业名称'] || userStore.user.enterprise,
    product: row.product || row['产品名称'] || '',
    date: row.date || row['业务日期'] || '',
    quantity: row.quantity || row['数量'] || '',
    check: row.check || row['关键状态'] || '',
    next: row.next || row['流转状态'] || '',
  })
}

async function confirmImport() {
  if (!importPreview.value.length) {
    ElMessage.warning('请先选择 CSV 或 JSON 文件')
    return
  }
  try {
    const response = await importBatches(batchType.value, importPreview.value)
    ensureSuccess(response, '导入失败')
    ElMessage.success(`已导入 ${importPreview.value.length} 条数据`)
    importDialogVisible.value = false
    importPreview.value = []
    await loadPageData()
  } catch (error) {
    ElMessage.error(error.message || '导入失败，请检查文件内容')
  }
}

function ensureSuccess(response, fallbackMessage) {
  if (response?.code !== 200) {
    throw new Error(response?.message || fallbackMessage)
  }
  return response.data
}

function downloadTemplate() {
  const headers = ['code', 'upstreamCode', 'enterprise', 'product', 'date', 'quantity', 'check', 'next']
  const sample = normalizeBatch({})
  downloadCsv(`${batchType.value}-template.csv`, [headers, headers.map((key) => sample[key] || '')])
}

function exportRows() {
  const headers = ['code', 'upstreamCode', 'enterprise', 'product', 'date', 'quantity', 'check', 'next']
  const csvRows = [
    headers,
    ...filteredRows.value.map((row) => headers.map((key) => row[key] || '')),
  ]
  downloadCsv(`${batchType.value}-batches.csv`, csvRows)
  ElMessage.success('已导出当前筛选结果')
}

function downloadCsv(filename, csvRows) {
  const content = csvRows.map((row) => row.map(escapeCsv).join(',')).join('\n')
  const blob = new Blob([`\ufeff${content}`], { type: 'text/csv;charset=utf-8;' })
  const link = document.createElement('a')
  link.href = URL.createObjectURL(blob)
  link.download = filename
  link.click()
  URL.revokeObjectURL(link.href)
}

function escapeCsv(value) {
  const text = String(value ?? '')
  return /[",\n]/.test(text) ? `"${text.replaceAll('"', '""')}"` : text
}
</script>

<template>
  <div class="neo-page">
    <section class="neo-page-hero">
      <div>
        <p class="neo-kicker">BATCH MANAGEMENT</p>
        <h1 class="neo-title">{{ config.title }}</h1>
        <p class="neo-desc">
          {{ config.desc }} 下游企业通过选择上游批次建立关联，当前企业只维护自己环节的数据。
        </p>
        <div class="neo-tags">
          <span>{{ config.stage }}</span>
          <span>{{ config.owner }}</span>
          <span>{{ config.handoff }}</span>
        </div>
      </div>
      <button class="neo-primary-btn" type="button" @click="openAddDialog">
        <el-icon><Plus /></el-icon>
        {{ config.action }}
      </button>
    </section>

    <section class="neo-stat-grid">
      <article v-for="item in stats" :key="item.label" class="neo-mini-card" :style="{ '--tone': item.tone }">
        <div class="card-icon"><el-icon><component :is="item.icon" /></el-icon></div>
        <div>
          <span>{{ item.label }}</span>
          <strong>{{ item.value }}</strong>
          <small>{{ item.note }}</small>
        </div>
      </article>
    </section>

    <section class="neo-panel">
      <div class="neo-toolbar">
        <div>
          <h2 class="neo-panel-title">批次列表</h2>
          <p class="neo-panel-note">搜索、导入、导出、查看详情、编辑与作废均可直接操作。</p>
        </div>
        <div class="toolbar-actions">
          <label class="neo-search">
            <el-icon><Search /></el-icon>
            <input v-model="searchKeyword" :placeholder="`搜索${config.codeLabel}、企业、产品`" />
          </label>
          <button class="neo-secondary-btn" type="button" @click="importDialogVisible = true"><el-icon><Upload /></el-icon>导入本环节数据</button>
          <button class="neo-secondary-btn" type="button" @click="exportRows"><el-icon><Download /></el-icon>导出</button>
        </div>
      </div>

      <table v-loading="loading" class="neo-table">
        <thead>
          <tr>
            <th>{{ config.codeLabel }}</th>
            <th v-if="hasUpstream">上游批号</th>
            <th>企业名称</th>
            <th>产品名称</th>
            <th>业务日期</th>
            <th>数量</th>
            <th>关键状态</th>
            <th>流转状态</th>
            <th>操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="row in filteredRows" :key="row.code">
            <td>{{ row.code }}</td>
            <td v-if="hasUpstream">{{ row.upstreamCode || '-' }}</td>
            <td>{{ row.enterprise }}</td>
            <td>{{ row.product }}</td>
            <td>{{ row.date }}</td>
            <td>{{ row.quantity }}</td>
            <td>{{ row.check }}</td>
            <td>
              <span class="neo-status" :class="row.next?.includes('待') ? 'warning' : 'success'">{{ row.next }}</span>
            </td>
            <td>
              <button class="neo-link-btn" type="button" @click="viewDetail(row)">详情</button>
              <button class="neo-link-btn" type="button" @click="openEditDialog(row)">编辑</button>
              <button class="neo-link-btn danger" type="button" @click="voidBatch(row)">作废</button>
            </td>
          </tr>
          <tr v-if="!filteredRows.length">
            <td class="empty-cell" :colspan="hasUpstream ? 9 : 8">暂无匹配数据</td>
          </tr>
        </tbody>
      </table>
    </section>

    <el-dialog v-model="addDialogVisible" :title="editingCode ? '编辑批次' : config.action" width="620px" class="neo-dialog">
      <el-form label-position="top">
        <el-form-item v-if="hasUpstream" :label="upstreamLabel">
          <el-select v-model="form.upstreamCode" placeholder="请选择上游批次" filterable>
            <el-option
              v-for="item in upstreamOptions"
              :key="item"
              :label="item"
              :value="item"
            />
          </el-select>
        </el-form-item>
        <div class="form-grid">
          <el-form-item :label="config.codeLabel">
            <el-input v-model="form.code" placeholder="系统可自动生成，也可手动填写" />
          </el-form-item>
          <el-form-item label="企业名称">
            <el-input v-model="form.enterprise" />
          </el-form-item>
          <el-form-item label="产品名称">
            <el-input v-model="form.product" placeholder="如：冷鲜猪肉" />
          </el-form-item>
          <el-form-item label="业务日期">
            <el-date-picker v-model="form.date" value-format="YYYY-MM-DD" type="date" />
          </el-form-item>
          <el-form-item label="数量">
            <el-input v-model="form.quantity" placeholder="如：500 头 / 4200 kg" />
          </el-form-item>
          <el-form-item label="关键状态">
            <el-input v-model="form.check" />
          </el-form-item>
        </div>
        <el-form-item label="流转状态">
          <el-input v-model="form.next" />
        </el-form-item>
      </el-form>
      <template #footer>
        <button class="neo-secondary-btn" type="button" @click="addDialogVisible = false">取消</button>
        <button class="neo-primary-btn" type="button" @click="submitBatch">保存批次</button>
      </template>
    </el-dialog>

    <el-dialog v-model="importDialogVisible" title="导入本环节数据" width="680px" class="neo-dialog">
      <div class="import-box">
        <el-icon><Upload /></el-icon>
        <strong>上传 CSV / JSON 批次数据</strong>
        <p>字段支持 code、upstreamCode、enterprise、product、date、quantity、check、next，也支持中文表头。</p>
        <input ref="fileInputRef" class="hidden-file" type="file" accept=".csv,.json,.txt" @change="handleFileChange" />
        <div class="import-actions">
          <button class="neo-secondary-btn" type="button" @click="downloadTemplate">下载模板</button>
          <button class="neo-secondary-btn" type="button" @click="openFilePicker">选择文件</button>
        </div>
      </div>
      <div v-if="importPreview.length" class="import-preview">
        <h3>待导入 {{ importPreview.length }} 条</h3>
        <p v-for="item in importPreview.slice(0, 4)" :key="item.code">{{ item.code }} · {{ item.enterprise }} · {{ item.product }}</p>
      </div>
      <template #footer>
        <button class="neo-secondary-btn" type="button" @click="importDialogVisible = false">关闭</button>
        <button class="neo-primary-btn" type="button" @click="confirmImport">确认导入</button>
      </template>
    </el-dialog>

    <el-dialog v-model="detailDialogVisible" title="批次详情" width="560px" class="neo-dialog">
      <dl v-if="selectedRow" class="detail-list">
        <div><dt>{{ config.codeLabel }}</dt><dd>{{ selectedRow.code }}</dd></div>
        <div v-if="hasUpstream"><dt>上游批号</dt><dd>{{ selectedRow.upstreamCode || '-' }}</dd></div>
        <div><dt>企业名称</dt><dd>{{ selectedRow.enterprise }}</dd></div>
        <div><dt>产品名称</dt><dd>{{ selectedRow.product }}</dd></div>
        <div><dt>业务日期</dt><dd>{{ selectedRow.date }}</dd></div>
        <div><dt>数量</dt><dd>{{ selectedRow.quantity }}</dd></div>
        <div><dt>关键状态</dt><dd>{{ selectedRow.check }}</dd></div>
        <div><dt>流转状态</dt><dd>{{ selectedRow.next }}</dd></div>
      </dl>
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

.neo-search {
  display: inline-flex;
  min-width: 270px;
  height: 36px;
  align-items: center;
  gap: 8px;
  padding: 0 12px;
  border: 1px solid rgba(153, 169, 189, 0.22);
  border-radius: 8px;
  color: #93a4b8;
  background: rgba(12, 17, 25, 0.36);
}

.neo-search input {
  width: 100%;
  border: 0;
  outline: 0;
  color: #dbe7f5;
  background: transparent;
}

.neo-search input::placeholder {
  color: #7f8da0;
}

.neo-table th:nth-last-child(1),
.neo-table td:nth-last-child(1) {
  width: 148px;
}

.empty-cell {
  padding: 28px 12px;
  color: #8fa0b4;
  text-align: center;
}

.form-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 0 16px;
}

.import-box {
  display: grid;
  place-items: center;
  min-height: 220px;
  padding: 24px;
  border: 1px dashed rgba(148, 163, 184, 0.42);
  border-radius: 10px;
  color: #dce6f2;
  text-align: center;
}

.import-box .el-icon {
  color: #73dfc3;
  font-size: 34px;
}

.import-box strong {
  margin-top: 10px;
  font-size: 18px;
}

.import-box p {
  max-width: 460px;
  margin: 8px 0 16px;
  color: #8fa0b4;
  line-height: 1.7;
}

.hidden-file {
  display: none;
}

.import-actions {
  display: flex;
  gap: 10px;
}

.import-preview {
  margin-top: 14px;
  padding: 14px 16px;
  border: 1px solid rgba(153, 169, 189, 0.18);
  border-radius: 8px;
  background: rgba(12, 17, 25, 0.3);
}

.import-preview h3 {
  margin: 0 0 8px;
  color: #edf3fb;
  font-size: 15px;
}

.import-preview p {
  margin: 5px 0;
  color: #98a8ba;
}

.detail-list {
  display: grid;
  gap: 10px;
  margin: 0;
}

.detail-list div {
  display: grid;
  grid-template-columns: 110px 1fr;
  gap: 14px;
  padding: 10px 12px;
  border: 1px solid rgba(153, 169, 189, 0.16);
  border-radius: 8px;
  background: rgba(12, 17, 25, 0.32);
}

.detail-list dt {
  color: #8fa0b4;
}

.detail-list dd {
  margin: 0;
  color: #eef5ff;
}

:global(.neo-dialog .el-dialog) {
  border: 1px solid rgba(148, 163, 184, 0.2);
  background: #171d28;
}

:global(.neo-dialog .el-dialog__title),
:global(.neo-dialog .el-form-item__label) {
  color: #edf3fb;
}

:global(.neo-dialog .el-dialog__body) {
  color: #dbe4ef;
}

@media (max-width: 700px) {
  .form-grid {
    grid-template-columns: 1fr;
  }
}
</style>
