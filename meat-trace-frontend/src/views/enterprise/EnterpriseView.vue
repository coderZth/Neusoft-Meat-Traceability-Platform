<script setup>
import { Connection, OfficeBuilding, Plus, Search, UserFilled } from '@element-plus/icons-vue'
import { enterprises } from '../../data/mock'

const enterpriseStats = [
  { label: '节点类型', value: '4 类', text: '养殖、屠宰、批发、零售', icon: OfficeBuilding, tone: '#73dfc3' },
  { label: '账号入口', value: '统一', text: '同一登录页按角色进入', icon: UserFilled, tone: '#7aa2ff' },
  { label: '关联方式', value: '批次引用', text: '下游选择上游批次关联', icon: Connection, tone: '#ef835f' },
]
</script>

<template>
  <div class="neo-page">
    <section class="neo-page-hero">
      <div>
        <p class="neo-kicker">ENTERPRISE REGISTRY</p>
        <h1 class="neo-title">企业管理</h1>
        <p class="neo-desc">
          维护平台入驻企业、企业类型和后台账号。四类业务数据分别在养殖、屠宰、批发、零售批次页面录入。
        </p>
      </div>
      <button class="neo-primary-btn" type="button">
        <el-icon><Plus /></el-icon>
        新增企业
      </button>
    </section>

    <section class="neo-stat-grid">
      <article v-for="item in enterpriseStats" :key="item.label" class="neo-mini-card" :style="{ '--tone': item.tone }">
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
          <h2 class="neo-panel-title">企业列表</h2>
          <p class="neo-panel-note">管理员维护企业基础信息，企业用户登录后只管理本企业业务数据。</p>
        </div>
        <div class="toolbar-actions">
          <div class="neo-search"><el-icon><Search /></el-icon>搜索企业名称、联系人</div>
          <button class="neo-secondary-btn" type="button">全部类型</button>
        </div>
      </div>

      <table class="neo-table">
        <thead>
          <tr>
            <th>企业名称</th>
            <th>企业类型</th>
            <th>联系人</th>
            <th>联系电话</th>
            <th>状态</th>
            <th>操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="row in enterprises" :key="row.id">
            <td>{{ row.name }}</td>
            <td>{{ row.type }}</td>
            <td>{{ row.contact }}</td>
            <td>{{ row.phone }}</td>
            <td><span class="neo-status success">{{ row.status }}</span></td>
            <td>
              <button class="neo-link-btn" type="button">编辑</button>
              <button class="neo-link-btn danger" type="button">禁用</button>
            </td>
          </tr>
        </tbody>
      </table>
    </section>
  </div>
</template>

<style scoped>
.toolbar-actions {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  justify-content: flex-end;
}

.neo-stat-grid {
  grid-template-columns: repeat(3, minmax(0, 1fr));
}

.neo-table th:nth-child(1),
.neo-table td:nth-child(1) {
  width: 28%;
}

.neo-table th:nth-child(6),
.neo-table td:nth-child(6) {
  width: 130px;
}

@media (max-width: 900px) {
  .neo-stat-grid {
    grid-template-columns: 1fr;
  }
}
</style>
