CREATE DATABASE IF NOT EXISTS meat_trace_system
  DEFAULT CHARACTER SET utf8mb4
  DEFAULT COLLATE utf8mb4_unicode_ci;

USE meat_trace_system;

DROP TABLE IF EXISTS import_record;
DROP TABLE IF EXISTS trace_code;
DROP TABLE IF EXISTS retail_batch;
DROP TABLE IF EXISTS wholesale_batch;
DROP TABLE IF EXISTS slaughter_batch;
DROP TABLE IF EXISTS breeding_batch;
DROP TABLE IF EXISTS enterprise;

CREATE TABLE enterprise (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '企业ID',
  name VARCHAR(100) NOT NULL COMMENT '企业名称',
  type VARCHAR(30) NOT NULL COMMENT '企业类型：BREEDING/SLAUGHTER/WHOLESALE/RETAIL',
  contact VARCHAR(50) COMMENT '联系人',
  phone VARCHAR(30) COMMENT '联系电话',
  address VARCHAR(200) COMMENT '企业地址',
  license_no VARCHAR(80) COMMENT '许可证编号',
  status VARCHAR(20) NOT NULL DEFAULT 'ENABLED' COMMENT 'ENABLED/DISABLED',
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) COMMENT '企业档案表';

CREATE TABLE breeding_batch (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '养殖批次ID',
  batch_code VARCHAR(50) NOT NULL UNIQUE COMMENT '养殖批号',
  enterprise_id BIGINT NOT NULL COMMENT '养殖企业ID',
  animal_type VARCHAR(50) COMMENT '动物类型',
  product_name VARCHAR(100) NOT NULL COMMENT '产品名称',
  in_date DATE COMMENT '入栏时间',
  out_date DATE COMMENT '出栏时间',
  quantity VARCHAR(50) COMMENT '数量',
  quarantine_result VARCHAR(50) COMMENT '检疫结果',
  manager VARCHAR(50) COMMENT '负责人',
  remark VARCHAR(500) COMMENT '备注',
  status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE' COMMENT 'ACTIVE/VOID/FLOWED',
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  CONSTRAINT fk_breeding_enterprise FOREIGN KEY (enterprise_id) REFERENCES enterprise(id)
) COMMENT '养殖批次表';

CREATE TABLE slaughter_batch (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '屠宰批次ID',
  batch_code VARCHAR(50) NOT NULL UNIQUE COMMENT '屠宰批号',
  breeding_batch_id BIGINT NOT NULL COMMENT '关联养殖批次ID',
  enterprise_id BIGINT NOT NULL COMMENT '屠宰企业ID',
  product_name VARCHAR(100) NOT NULL COMMENT '产品名称',
  slaughter_time DATETIME COMMENT '屠宰时间',
  quantity VARCHAR(50) COMMENT '加工数量',
  quarantine_result VARCHAR(50) COMMENT '检疫结果',
  process_method VARCHAR(100) COMMENT '加工方式',
  manager VARCHAR(50) COMMENT '负责人',
  remark VARCHAR(500) COMMENT '备注',
  status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  CONSTRAINT fk_slaughter_breeding FOREIGN KEY (breeding_batch_id) REFERENCES breeding_batch(id),
  CONSTRAINT fk_slaughter_enterprise FOREIGN KEY (enterprise_id) REFERENCES enterprise(id)
) COMMENT '屠宰批次表';

CREATE TABLE wholesale_batch (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '批发批次ID',
  batch_code VARCHAR(50) NOT NULL UNIQUE COMMENT '批发批号',
  slaughter_batch_id BIGINT NOT NULL COMMENT '关联屠宰批次ID',
  enterprise_id BIGINT NOT NULL COMMENT '批发商ID',
  product_name VARCHAR(100) NOT NULL COMMENT '产品名称',
  inbound_time DATETIME COMMENT '入库时间',
  outbound_time DATETIME COMMENT '出库时间',
  quantity VARCHAR(50) COMMENT '批发数量',
  cold_chain_temperature VARCHAR(50) COMMENT '冷链温度',
  transport_method VARCHAR(100) COMMENT '运输方式',
  vehicle_no VARCHAR(50) COMMENT '运输车辆',
  target_retailer VARCHAR(100) COMMENT '流向零售商',
  remark VARCHAR(500) COMMENT '备注',
  status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  CONSTRAINT fk_wholesale_slaughter FOREIGN KEY (slaughter_batch_id) REFERENCES slaughter_batch(id),
  CONSTRAINT fk_wholesale_enterprise FOREIGN KEY (enterprise_id) REFERENCES enterprise(id)
) COMMENT '批发批次表';

CREATE TABLE retail_batch (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '零售批次ID',
  batch_code VARCHAR(50) NOT NULL UNIQUE COMMENT '零售批号',
  wholesale_batch_id BIGINT NOT NULL COMMENT '关联批发批次ID',
  enterprise_id BIGINT NOT NULL COMMENT '零售商ID',
  product_name VARCHAR(100) NOT NULL COMMENT '产品名称',
  shop_name VARCHAR(100) COMMENT '销售门店',
  shelf_time DATETIME COMMENT '上架时间',
  price VARCHAR(50) COMMENT '销售价格',
  shelf_life VARCHAR(50) COMMENT '保质期',
  quantity VARCHAR(50) COMMENT '零售数量',
  manager VARCHAR(50) COMMENT '负责人',
  remark VARCHAR(500) COMMENT '备注',
  status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  CONSTRAINT fk_retail_wholesale FOREIGN KEY (wholesale_batch_id) REFERENCES wholesale_batch(id),
  CONSTRAINT fk_retail_enterprise FOREIGN KEY (enterprise_id) REFERENCES enterprise(id)
) COMMENT '零售批次表';

CREATE TABLE trace_code (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '溯源码ID',
  trace_code VARCHAR(80) NOT NULL UNIQUE COMMENT '溯源码',
  retail_batch_id BIGINT NOT NULL COMMENT '关联零售批次ID',
  status VARCHAR(30) NOT NULL DEFAULT 'NORMAL' COMMENT 'NORMAL/VOID',
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_trace_retail FOREIGN KEY (retail_batch_id) REFERENCES retail_batch(id)
) COMMENT '溯源码表';

CREATE TABLE import_record (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '导入记录ID',
  module_type VARCHAR(30) NOT NULL COMMENT '导入模块：BREEDING/SLAUGHTER/WHOLESALE/RETAIL',
  file_name VARCHAR(200) COMMENT '文件名',
  total_count INT NOT NULL DEFAULT 0 COMMENT '总条数',
  success_count INT NOT NULL DEFAULT 0 COMMENT '成功条数',
  fail_count INT NOT NULL DEFAULT 0 COMMENT '失败条数',
  status VARCHAR(30) NOT NULL DEFAULT 'SUCCESS' COMMENT 'SUCCESS/FAILED/PARTIAL',
  message VARCHAR(500) COMMENT '导入说明',
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
) COMMENT '数据导入记录表';

CREATE INDEX idx_enterprise_type ON enterprise(type);
CREATE INDEX idx_breeding_code ON breeding_batch(batch_code);
CREATE INDEX idx_slaughter_code ON slaughter_batch(batch_code);
CREATE INDEX idx_wholesale_code ON wholesale_batch(batch_code);
CREATE INDEX idx_retail_code ON retail_batch(batch_code);
CREATE INDEX idx_trace_code ON trace_code(trace_code);
