export const enterprises = [
  { id: 1, name: '冀鲜源养殖场', type: '养殖企业', contact: '王经理', phone: '13800010001', status: '启用' },
  { id: 2, name: '安平肉联屠宰厂', type: '屠宰企业', contact: '李主管', phone: '13800010002', status: '启用' },
  { id: 3, name: '华北冷链批发中心', type: '批发商', contact: '赵经理', phone: '13800010003', status: '启用' },
  { id: 4, name: '万家生鲜超市', type: '零售商', contact: '刘店长', phone: '13800010004', status: '启用' },
]

export const batchConfig = {
  breeding: {
    title: '养殖批次管理',
    desc: '记录肉类源头、动物类型、养殖周期与出栏检疫信息。',
    action: '新增养殖批次',
    codeLabel: '养殖批号',
    stage: '上游源头',
    owner: '养殖企业登录后维护本企业批次',
    handoff: '下游屠宰企业引用养殖批号创建屠宰批次',
    stat: '2 个批次',
    rows: [
      { code: 'YZ20260703001', enterprise: '冀鲜源养殖场', product: '冷鲜猪肉', date: '2026-07-03', quantity: '500 头', check: '合格', next: '已流转' },
      { code: 'YZ20260702008', enterprise: '冀鲜源养殖场', product: '精品牛肉', date: '2026-07-02', quantity: '86 头', check: '合格', next: '待屠宰' },
    ],
  },
  slaughter: {
    title: '屠宰批次管理',
    desc: '关联养殖批次，记录屠宰时间、加工数量与检疫结果。',
    action: '新增屠宰批次',
    codeLabel: '屠宰批号',
    stage: '中游加工',
    owner: '屠宰企业选择上游养殖批次后录入',
    handoff: '批发商引用屠宰批号继续记录冷链流通',
    stat: '2 个批次',
    rows: [
      { code: 'TZ20260703001', enterprise: '安平肉联屠宰厂', product: '冷鲜猪肉', date: '2026-07-03', quantity: '4200 kg', check: '合格', next: '已批发' },
      { code: 'TZ20260702003', enterprise: '安平肉联屠宰厂', product: '精品牛肉', date: '2026-07-02', quantity: '1600 kg', check: '合格', next: '待批发' },
    ],
  },
  wholesale: {
    title: '批发批次管理',
    desc: '记录入库、出库、冷链温度、运输方式和流向零售商。',
    action: '新增批发批次',
    codeLabel: '批发批号',
    stage: '中游流通',
    owner: '批发商维护入库、出库、温度和运输数据',
    handoff: '零售商引用批发批号创建零售批次',
    stat: '2 个批次',
    rows: [
      { code: 'PF20260703001', enterprise: '华北冷链批发中心', product: '冷鲜猪肉', date: '2026-07-04', quantity: '2600 kg', check: '0-4℃', next: '已零售' },
      { code: 'PF20260702004', enterprise: '华北冷链批发中心', product: '精品牛肉', date: '2026-07-03', quantity: '900 kg', check: '0-4℃', next: '待零售' },
    ],
  },
  retail: {
    title: '零售批次管理',
    desc: '登记最终销售门店、上架时间、价格与保质期，并生成溯源码。',
    action: '新增零售批次',
    codeLabel: '零售批号',
    stage: '下游销售',
    owner: '零售商维护上架、门店、价格和保质期',
    handoff: '零售批次生成溯源码后开放消费者查询',
    stat: '2 个批次',
    rows: [
      { code: 'LS20260704001', enterprise: '万家生鲜超市', product: '冷鲜猪肉', date: '2026-07-04', quantity: '800 kg', check: '3 天', next: '已生成溯源码' },
      { code: 'LS20260704002', enterprise: '万家生鲜超市', product: '精品牛肉', date: '2026-07-04', quantity: '300 kg', check: '5 天', next: '待生成' },
    ],
  },
}

export const traceList = [
  { code: 'NFTS-20260704-0001', product: '冷鲜猪肉', retailBatch: 'LS20260704001', shop: '万家生鲜超市和平路店', createdAt: '2026-07-04 10:30', status: '正常' },
  { code: 'NFTS-20260704-0002', product: '精品牛肉', retailBatch: 'LS20260704002', shop: '万家生鲜超市学院路店', createdAt: '2026-07-04 11:10', status: '正常' },
]

export const traceDetail = {
  code: 'NFTS-20260704-0001',
  product: '冷鲜猪肉',
  summary: {
    retail: '万家生鲜超市和平路店',
    price: '29.9 元/kg',
    shelfLife: '3 天',
    result: '全流程检疫合格',
  },
  timeline: [
    { stage: '养殖源头', company: '冀鲜源养殖场', batch: 'YZ20260703001', time: '2026-07-03 08:00', info: '出栏 500 头，检疫结果合格' },
    { stage: '屠宰加工', company: '安平肉联屠宰厂', batch: 'TZ20260703001', time: '2026-07-03 13:00', info: '屠宰加工 4200 kg，检疫结果合格' },
    { stage: '冷链批发', company: '华北冷链批发中心', batch: 'PF20260703001', time: '2026-07-04 08:20', info: '冷链运输，温度保持 0-4℃' },
    { stage: '零售上架', company: '万家生鲜超市', batch: 'LS20260704001', time: '2026-07-04 10:00', info: '和平路店上架销售，系统生成溯源码' },
  ],
}
