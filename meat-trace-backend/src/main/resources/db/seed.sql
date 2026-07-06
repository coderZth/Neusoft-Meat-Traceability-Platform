USE meat_trace_system;

INSERT INTO enterprise (id, name, type, contact, phone, address, license_no, status) VALUES
(1, '冀鲜源养殖场', 'BREEDING', '王经理', '13800010001', '河北省石家庄市鹿泉区', 'BREED-HEB-2026-001', 'ENABLED'),
(2, '安平肉联屠宰厂', 'SLAUGHTER', '李主管', '13800010002', '河北省衡水市安平县', 'SLAUGHTER-HEB-2026-002', 'ENABLED'),
(3, '华北冷链批发中心', 'WHOLESALE', '赵经理', '13800010003', '河北省保定市莲池区', 'WHOLESALE-HEB-2026-003', 'ENABLED'),
(4, '万家生鲜超市', 'RETAIL', '刘店长', '13800010004', '河北省邯郸市丛台区', 'RETAIL-HEB-2026-004', 'ENABLED');

INSERT INTO breeding_batch
  (id, batch_code, enterprise_id, animal_type, product_name, in_date, out_date, quantity, quarantine_result, manager, remark, status)
VALUES
  (1, 'YZ20260703001', 1, '生猪', '冷鲜猪肉', '2026-03-08', '2026-07-03', '500 头', '合格', '王经理', '饲养记录完整，出栏检疫合格', 'FLOWED'),
  (2, 'YZ20260702008', 1, '肉牛', '精品牛肉', '2026-01-16', '2026-07-02', '86 头', '合格', '王经理', '待下游屠宰企业确认', 'ACTIVE');

INSERT INTO slaughter_batch
  (id, batch_code, breeding_batch_id, enterprise_id, product_name, slaughter_time, quantity, quarantine_result, process_method, manager, remark, status)
VALUES
  (1, 'TZ20260703001', 1, 2, '冷鲜猪肉', '2026-07-03 13:00:00', '4200 kg', '合格', '分割冷鲜', '李主管', '关联养殖批次 YZ20260703001', 'FLOWED'),
  (2, 'TZ20260702003', 2, 2, '精品牛肉', '2026-07-02 15:30:00', '1600 kg', '合格', '排酸分割', '李主管', '待批发商确认入库', 'ACTIVE');

INSERT INTO wholesale_batch
  (id, batch_code, slaughter_batch_id, enterprise_id, product_name, inbound_time, outbound_time, quantity, cold_chain_temperature, transport_method, vehicle_no, target_retailer, remark, status)
VALUES
  (1, 'PF20260703001', 1, 3, '冷鲜猪肉', '2026-07-04 08:20:00', '2026-07-04 09:30:00', '2600 kg', '0-4℃', '冷链车', '冀A-C8888', '万家生鲜超市和平路店', '冷链温度正常', 'FLOWED'),
  (2, 'PF20260702004', 2, 3, '精品牛肉', '2026-07-03 10:10:00', NULL, '900 kg', '0-4℃', '冷链车', '冀A-C6688', '万家生鲜超市学院路店', '待零售商确认', 'ACTIVE');

INSERT INTO retail_batch
  (id, batch_code, wholesale_batch_id, enterprise_id, product_name, shop_name, shelf_time, price, shelf_life, quantity, manager, remark, status)
VALUES
  (1, 'LS20260704001', 1, 4, '冷鲜猪肉', '万家生鲜超市和平路店', '2026-07-04 10:00:00', '29.9 元/kg', '3 天', '800 kg', '刘店长', '已生成溯源码并开放查询', 'FLOWED'),
  (2, 'LS20260704002', 2, 4, '精品牛肉', '万家生鲜超市学院路店', '2026-07-04 11:10:00', '68.0 元/kg', '5 天', '300 kg', '刘店长', '待生成溯源码', 'ACTIVE');

INSERT INTO trace_code (id, trace_code, retail_batch_id, status, create_time) VALUES
  (1, 'NFTS-20260704-0001', 1, 'NORMAL', '2026-07-04 10:30:00');

INSERT INTO import_record (module_type, file_name, total_count, success_count, fail_count, status, message) VALUES
  ('BREEDING', 'breeding-demo.csv', 2, 2, 0, 'SUCCESS', '初始化养殖批次演示数据'),
  ('SLAUGHTER', 'slaughter-demo.csv', 2, 2, 0, 'SUCCESS', '初始化屠宰批次演示数据'),
  ('WHOLESALE', 'wholesale-demo.csv', 2, 2, 0, 'SUCCESS', '初始化批发批次演示数据'),
  ('RETAIL', 'retail-demo.csv', 2, 2, 0, 'SUCCESS', '初始化零售批次演示数据');
