<script setup>
import { Check, DataAnalysis, OfficeBuilding, Tickets } from '@element-plus/icons-vue'

const metrics = [
  { label: '入驻企业', value: 24, note: '覆盖四类节点企业', tone: '#73dfc3', icon: OfficeBuilding },
  { label: '产品批次', value: 168, note: '本周新增 32 批', tone: '#7aa2ff', icon: Tickets },
  { label: '溯源码', value: 96, note: '零售端自动生成', tone: '#ef835f', icon: DataAnalysis },
  { label: '合格率', value: '99%', note: '异常批次 1 条', tone: '#35c58f', icon: Check },
]

const flow = [
  { title: '养殖源头', text: '录入出栏、动物类型、源头检疫。', tag: '上游' },
  { title: '屠宰加工', text: '选择养殖批次，登记屠宰和检疫。', tag: '中游' },
  { title: '冷链批发', text: '记录入库、出库、温度和流向。', tag: '中游' },
  { title: '零售溯源', text: '生成溯源码，消费者公开查询。', tag: '下游' },
]
</script>

<template>
  <div class="neo-page">
    <section class="neo-page-hero">
      <div>
        <p class="neo-kicker">UNIFIED TRACE WORKSPACE</p>
        <h1 class="neo-title">肉类食品全流程溯源工作台</h1>
        <p class="neo-desc">
          一个后台入口覆盖管理员、养殖企业、屠宰企业、批发商和零售商。不同角色进入同一套界面，但只处理自己环节的数据。
        </p>
        <div class="neo-tags">
          <span>系统管理员</span>
          <span>养殖企业</span>
          <span>屠宰企业</span>
          <span>批发商</span>
          <span>零售商</span>
        </div>
      </div>
      <router-link to="/trace-query" class="neo-primary-btn">公开溯源查询</router-link>
    </section>

    <section class="neo-stat-grid">
      <article v-for="item in metrics" :key="item.label" class="neo-mini-card" :style="{ '--tone': item.tone }">
        <div class="card-icon"><el-icon><component :is="item.icon" /></el-icon></div>
        <div>
          <span>{{ item.label }}</span>
          <strong>{{ item.value }}</strong>
          <small>{{ item.note }}</small>
        </div>
      </article>
    </section>

    <section class="neo-panel">
      <div class="neo-panel-head">
        <div>
          <h2 class="neo-panel-title">业务流转链路</h2>
          <p class="neo-panel-note">每个环节维护自身批次，下游通过选择上游批次建立追溯关系。</p>
        </div>
      </div>
      <div class="flow-grid">
        <article v-for="item in flow" :key="item.title" class="flow-card">
          <span>{{ item.tag }}</span>
          <strong>{{ item.title }}</strong>
          <p>{{ item.text }}</p>
        </article>
      </div>
    </section>
  </div>
</template>

<style scoped>
.flow-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 14px;
  margin-top: 18px;
}

.flow-card {
  min-height: 140px;
  padding: 18px;
  border: 1px solid rgba(153, 169, 189, 0.16);
  border-radius: 10px;
  background: rgba(14, 19, 27, 0.52);
}

.flow-card span,
.flow-card strong {
  display: block;
}

.flow-card span {
  color: #73dfc3;
  font-size: 12px;
  font-weight: 850;
}

.flow-card strong {
  margin-top: 16px;
  color: #edf3fb;
  font-size: 21px;
}

.flow-card p {
  margin: 10px 0 0;
  color: #91a0b3;
  line-height: 1.7;
}

@media (max-width: 1000px) {
  .flow-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}

@media (max-width: 640px) {
  .flow-grid {
    grid-template-columns: 1fr;
  }
}
</style>
