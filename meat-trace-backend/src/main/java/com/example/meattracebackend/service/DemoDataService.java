package com.example.meattracebackend.service;

import com.example.meattracebackend.common.UserRole;
import com.example.meattracebackend.dto.BatchCreateRequest;
import com.example.meattracebackend.dto.RegisterRequest;
import com.example.meattracebackend.dto.TraceCodeCreateRequest;
import com.example.meattracebackend.entity.BatchRecord;
import com.example.meattracebackend.entity.Enterprise;
import com.example.meattracebackend.entity.TraceCode;
import com.example.meattracebackend.entity.UserAccount;
import com.example.meattracebackend.vo.LoginResponse;
import com.example.meattracebackend.vo.TraceDetailResponse;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Service;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class DemoDataService {
    private final JdbcTemplate jdbcTemplate;
    private final Map<String, UserAccount> accounts = new HashMap<>();
    private final Map<String, String> tokens = new HashMap<>();

    public DemoDataService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
        seedAccount("admin", "123456", "系统管理员", UserRole.ADMIN, "东软食品溯源平台");
        seedAccount("breeding", "123456", "养殖管理员", UserRole.BREEDING, "冀鲜源养殖场");
        seedAccount("slaughter", "123456", "屠宰管理员", UserRole.SLAUGHTER, "安平肉联屠宰厂");
        seedAccount("wholesale", "123456", "批发管理员", UserRole.WHOLESALE, "华北冷链批发中心");
        seedAccount("retail", "123456", "零售管理员", UserRole.RETAIL, "万家生鲜超市");
    }

    private void seedAccount(String username, String password, String name, UserRole role, String enterprise) {
        accounts.put(username, new UserAccount(username, password, name, role, enterprise));
    }

    public LoginResponse login(String username, String password, UserRole selectedRole) {
        UserAccount account = accounts.get(username);
        if (account == null) {
            throw new IllegalArgumentException("账号不存在");
        }
        if (!account.password().equals(password)) {
            throw new IllegalArgumentException("密码错误");
        }
        if (account.role() != selectedRole) {
            throw new IllegalArgumentException("所选身份与账号角色不一致");
        }
        return buildLoginResponse(account);
    }

    public LoginResponse register(RegisterRequest request) {
        validatePassword(request.password(), request.confirmPassword());
        if (accounts.containsKey(request.username())) {
            throw new IllegalArgumentException("账号已存在");
        }
        UserAccount account = new UserAccount(
                request.username(),
                request.password(),
                request.name(),
                request.role(),
                request.enterprise()
        );
        accounts.put(account.username(), account);
        return buildLoginResponse(account);
    }

    public LoginResponse findByToken(String token) {
        String username = tokens.get(token);
        if (username == null || !accounts.containsKey(username)) {
            throw new IllegalArgumentException("登录状态已失效");
        }
        return buildLoginResponse(accounts.get(username), token);
    }

    public boolean logout(String token) {
        return tokens.remove(token) != null;
    }

    private void validatePassword(String password, String confirmPassword) {
        if (!password.equals(confirmPassword)) {
            throw new IllegalArgumentException("两次密码不一致");
        }
        if (password.length() < 6 || !password.matches(".*\\d.*") || !password.matches(".*[A-Za-z].*")) {
            throw new IllegalArgumentException("密码至少 6 位，且包含字母和数字");
        }
    }

    private LoginResponse buildLoginResponse(UserAccount account) {
        String token = "nfts-token-" + account.username() + "-" + System.currentTimeMillis();
        tokens.put(token, account.username());
        return buildLoginResponse(account, token);
    }

    private LoginResponse buildLoginResponse(UserAccount account, String token) {
        Map<UserRole, String> labels = new EnumMap<>(UserRole.class);
        labels.put(UserRole.ADMIN, "系统管理员");
        labels.put(UserRole.BREEDING, "养殖企业");
        labels.put(UserRole.SLAUGHTER, "屠宰企业");
        labels.put(UserRole.WHOLESALE, "批发商");
        labels.put(UserRole.RETAIL, "零售商");

        Map<UserRole, String> homes = new EnumMap<>(UserRole.class);
        homes.put(UserRole.ADMIN, "/dashboard");
        homes.put(UserRole.BREEDING, "/breeding");
        homes.put(UserRole.SLAUGHTER, "/slaughter");
        homes.put(UserRole.WHOLESALE, "/wholesale");
        homes.put(UserRole.RETAIL, "/retail");

        Map<UserRole, List<String>> menus = new EnumMap<>(UserRole.class);
        menus.put(UserRole.ADMIN, List.of("/dashboard", "/enterprise", "/breeding", "/slaughter", "/wholesale", "/retail", "/trace-code"));
        menus.put(UserRole.BREEDING, List.of("/breeding"));
        menus.put(UserRole.SLAUGHTER, List.of("/slaughter"));
        menus.put(UserRole.WHOLESALE, List.of("/wholesale"));
        menus.put(UserRole.RETAIL, List.of("/retail", "/trace-code"));

        return new LoginResponse(
                token,
                account.name(),
                account.role(),
                labels.get(account.role()),
                account.enterprise(),
                homes.get(account.role()),
                menus.get(account.role())
        );
    }

    public List<Enterprise> listEnterprises() {
        return jdbcTemplate.query("""
                SELECT id, name, type, contact, phone, status
                FROM enterprise
                ORDER BY id
                """, (rs, rowNum) -> new Enterprise(
                rs.getLong("id"),
                rs.getString("name"),
                enterpriseTypeLabel(rs.getString("type")),
                rs.getString("contact"),
                rs.getString("phone"),
                statusLabel(rs.getString("status"))
        ));
    }

    public List<BatchRecord> listBatches(String type) {
        return switch (type) {
            case "breeding" -> listBreedingBatches();
            case "slaughter" -> listSlaughterBatches();
            case "wholesale" -> listWholesaleBatches();
            case "retail" -> listRetailBatches();
            default -> List.of();
        };
    }

    private List<BatchRecord> listBreedingBatches() {
        return jdbcTemplate.query("""
                SELECT b.batch_code, e.name enterprise, b.product_name, b.out_date, b.in_date,
                       b.quantity, b.quarantine_result, b.status
                FROM breeding_batch b
                JOIN enterprise e ON b.enterprise_id = e.id
                WHERE b.status <> 'VOID'
                ORDER BY b.id DESC
                """, (rs, rowNum) -> new BatchRecord(
                "breeding",
                rs.getString("batch_code"),
                null,
                rs.getString("enterprise"),
                rs.getString("product_name"),
                firstDate(rs.getString("out_date"), rs.getString("in_date")),
                rs.getString("quantity"),
                rs.getString("quarantine_result"),
                batchNext("breeding", rs.getString("status"))
        ));
    }

    private List<BatchRecord> listSlaughterBatches() {
        return jdbcTemplate.query("""
                SELECT s.batch_code, b.batch_code upstream_code, e.name enterprise, s.product_name,
                       DATE(s.slaughter_time) business_date, s.quantity, s.quarantine_result, s.status
                FROM slaughter_batch s
                JOIN breeding_batch b ON s.breeding_batch_id = b.id
                JOIN enterprise e ON s.enterprise_id = e.id
                WHERE s.status <> 'VOID'
                ORDER BY s.id DESC
                """, (rs, rowNum) -> new BatchRecord(
                "slaughter",
                rs.getString("batch_code"),
                rs.getString("upstream_code"),
                rs.getString("enterprise"),
                rs.getString("product_name"),
                rs.getString("business_date"),
                rs.getString("quantity"),
                rs.getString("quarantine_result"),
                batchNext("slaughter", rs.getString("status"))
        ));
    }

    private List<BatchRecord> listWholesaleBatches() {
        return jdbcTemplate.query("""
                SELECT w.batch_code, s.batch_code upstream_code, e.name enterprise, w.product_name,
                       DATE(COALESCE(w.outbound_time, w.inbound_time)) business_date,
                       w.quantity, w.cold_chain_temperature, w.status
                FROM wholesale_batch w
                JOIN slaughter_batch s ON w.slaughter_batch_id = s.id
                JOIN enterprise e ON w.enterprise_id = e.id
                WHERE w.status <> 'VOID'
                ORDER BY w.id DESC
                """, (rs, rowNum) -> new BatchRecord(
                "wholesale",
                rs.getString("batch_code"),
                rs.getString("upstream_code"),
                rs.getString("enterprise"),
                rs.getString("product_name"),
                rs.getString("business_date"),
                rs.getString("quantity"),
                rs.getString("cold_chain_temperature"),
                batchNext("wholesale", rs.getString("status"))
        ));
    }

    private List<BatchRecord> listRetailBatches() {
        return jdbcTemplate.query("""
                SELECT r.batch_code, w.batch_code upstream_code, e.name enterprise, r.product_name,
                       DATE(r.shelf_time) business_date, r.quantity, r.shelf_life, r.status
                FROM retail_batch r
                JOIN wholesale_batch w ON r.wholesale_batch_id = w.id
                JOIN enterprise e ON r.enterprise_id = e.id
                WHERE r.status <> 'VOID'
                ORDER BY r.id DESC
                """, (rs, rowNum) -> new BatchRecord(
                "retail",
                rs.getString("batch_code"),
                rs.getString("upstream_code"),
                rs.getString("enterprise"),
                rs.getString("product_name"),
                rs.getString("business_date"),
                rs.getString("quantity"),
                rs.getString("shelf_life"),
                batchNext("retail", rs.getString("status"))
        ));
    }

    public BatchRecord createBatch(String type, BatchCreateRequest request) {
        return switch (type) {
            case "breeding" -> createBreedingBatch(request);
            case "slaughter" -> createSlaughterBatch(request);
            case "wholesale" -> createWholesaleBatch(request);
            case "retail" -> createRetailBatch(request);
            default -> throw new IllegalArgumentException("未知批次类型");
        };
    }

    public List<BatchRecord> importBatches(String type, List<BatchCreateRequest> requests) {
        List<BatchRecord> imported = new ArrayList<>();
        int failCount = 0;
        for (BatchCreateRequest request : requests) {
            try {
                imported.add(createBatch(type, request));
            } catch (RuntimeException error) {
                failCount++;
            }
        }
        jdbcTemplate.update("""
                INSERT INTO import_record (module_type, file_name, total_count, success_count, fail_count, status, message)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """,
                type.toUpperCase(),
                type + "-import.csv",
                requests.size(),
                imported.size(),
                failCount,
                failCount == 0 ? "SUCCESS" : "PARTIAL",
                "前端导入批次数据"
        );
        return imported;
    }

    public BatchRecord updateBatch(String type, String code, BatchCreateRequest request) {
        boolean exists = batchExists(type, code);
        if (!exists) {
            return createBatch(type, request);
        }
        Long enterpriseId = findOrCreateEnterprise(request.enterprise(), enterpriseType(type));
        switch (type) {
            case "breeding" -> jdbcTemplate.update("""
                    UPDATE breeding_batch
                    SET batch_code = ?, enterprise_id = ?, product_name = ?, out_date = ?, quantity = ?,
                        quarantine_result = ?, status = ?
                    WHERE batch_code = ?
                    """, request.code(), enterpriseId, request.product(), request.date(), request.quantity(),
                    request.check(), statusFromNext(request.next()), code);
            case "slaughter" -> jdbcTemplate.update("""
                    UPDATE slaughter_batch
                    SET batch_code = ?, breeding_batch_id = ?, enterprise_id = ?, product_name = ?,
                        slaughter_time = ?, quantity = ?, quarantine_result = ?, status = ?
                    WHERE batch_code = ?
                    """, request.code(), findBatchId("breeding", request.upstreamCode()), enterpriseId,
                    request.product(), dateTime(request.date()), request.quantity(), request.check(),
                    statusFromNext(request.next()), code);
            case "wholesale" -> jdbcTemplate.update("""
                    UPDATE wholesale_batch
                    SET batch_code = ?, slaughter_batch_id = ?, enterprise_id = ?, product_name = ?,
                        inbound_time = ?, outbound_time = ?, quantity = ?, cold_chain_temperature = ?, status = ?
                    WHERE batch_code = ?
                    """, request.code(), findBatchId("slaughter", request.upstreamCode()), enterpriseId,
                    request.product(), dateTime(request.date()), dateTime(request.date()), request.quantity(),
                    request.check(), statusFromNext(request.next()), code);
            case "retail" -> jdbcTemplate.update("""
                    UPDATE retail_batch
                    SET batch_code = ?, wholesale_batch_id = ?, enterprise_id = ?, product_name = ?,
                        shelf_time = ?, quantity = ?, shelf_life = ?, status = ?
                    WHERE batch_code = ?
                    """, request.code(), findBatchId("wholesale", request.upstreamCode()), enterpriseId,
                    request.product(), dateTime(request.date()), request.quantity(), request.check(),
                    statusFromNext(request.next()), code);
            default -> throw new IllegalArgumentException("未知批次类型");
        }
        return findBatchByCode(type, request.code());
    }

    public boolean deleteBatch(String type, String code) {
        String table = tableName(type);
        return jdbcTemplate.update("UPDATE " + table + " SET status = 'VOID' WHERE batch_code = ?", code) > 0;
    }

    public List<TraceCode> listTraceCodes() {
        return jdbcTemplate.query("""
                SELECT t.trace_code, r.product_name, r.batch_code retail_batch, r.shop_name,
                       DATE_FORMAT(t.create_time, '%Y-%m-%d %H:%i') created_at, t.status
                FROM trace_code t
                JOIN retail_batch r ON t.retail_batch_id = r.id
                WHERE t.status <> 'VOID'
                ORDER BY t.id DESC
                """, (rs, rowNum) -> new TraceCode(
                rs.getString("trace_code"),
                rs.getString("product_name"),
                rs.getString("retail_batch"),
                rs.getString("shop_name"),
                rs.getString("created_at"),
                traceStatusLabel(rs.getString("status"))
        ));
    }

    public TraceCode createTraceCode(TraceCodeCreateRequest request) {
        Long retailBatchId = findBatchId("retail", request.retailBatch());
        Integer activeTraceCount = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM trace_code WHERE retail_batch_id = ? AND status <> 'VOID'",
                Integer.class,
                retailBatchId
        );
        if (activeTraceCount != null && activeTraceCount > 0) {
            throw new IllegalArgumentException("该零售批次已生成溯源码");
        }
        Integer total = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM trace_code", Integer.class);
        String code = "NFTS-" + java.time.LocalDate.now().toString().replace("-", "") + "-" + String.format("%04d", (total == null ? 0 : total) + 1);
        jdbcTemplate.update(
                "INSERT INTO trace_code (trace_code, retail_batch_id, status) VALUES (?, ?, 'NORMAL')",
                code,
                retailBatchId
        );
        jdbcTemplate.update(
                "UPDATE retail_batch SET shop_name = COALESCE(NULLIF(?, ''), shop_name), status = 'FLOWED' WHERE id = ?",
                request.shop(),
                retailBatchId
        );
        return listTraceCodes().stream()
                .filter(item -> item.code().equals(code))
                .findFirst()
                .orElseThrow();
    }

    public boolean deleteTraceCode(String traceCode) {
        return jdbcTemplate.update("UPDATE trace_code SET status = 'VOID' WHERE trace_code = ?", traceCode) > 0;
    }

    public TraceDetailResponse traceDetail(String traceCode) {
        return jdbcTemplate.queryForObject("""
                SELECT t.trace_code, r.product_name, r.shop_name, r.price, r.shelf_life,
                       r.batch_code retail_code, DATE_FORMAT(r.shelf_time, '%Y-%m-%d %H:%i') retail_time,
                       w.batch_code wholesale_code, DATE_FORMAT(w.inbound_time, '%Y-%m-%d %H:%i') wholesale_time,
                       w.cold_chain_temperature,
                       s.batch_code slaughter_code, DATE_FORMAT(s.slaughter_time, '%Y-%m-%d %H:%i') slaughter_time,
                       s.quarantine_result slaughter_check,
                       b.batch_code breeding_code, DATE_FORMAT(b.out_date, '%Y-%m-%d 08:00') breeding_time,
                       b.quantity breeding_quantity, b.quarantine_result breeding_check,
                       eb.name breeding_enterprise, es.name slaughter_enterprise, ew.name wholesale_enterprise, er.name retail_enterprise
                FROM trace_code t
                JOIN retail_batch r ON t.retail_batch_id = r.id
                JOIN wholesale_batch w ON r.wholesale_batch_id = w.id
                JOIN slaughter_batch s ON w.slaughter_batch_id = s.id
                JOIN breeding_batch b ON s.breeding_batch_id = b.id
                JOIN enterprise eb ON b.enterprise_id = eb.id
                JOIN enterprise es ON s.enterprise_id = es.id
                JOIN enterprise ew ON w.enterprise_id = ew.id
                JOIN enterprise er ON r.enterprise_id = er.id
                WHERE t.trace_code = ? AND t.status <> 'VOID'
                """, (rs, rowNum) -> new TraceDetailResponse(
                rs.getString("trace_code"),
                rs.getString("product_name"),
                new TraceDetailResponse.Summary(
                        rs.getString("shop_name"),
                        rs.getString("price"),
                        rs.getString("shelf_life"),
                        "全流程检疫合格"
                ),
                List.of(
                        new TraceDetailResponse.TimelineItem("养殖源头", rs.getString("breeding_enterprise"), rs.getString("breeding_code"), rs.getString("breeding_time"), "出栏 " + rs.getString("breeding_quantity") + "，检疫结果" + rs.getString("breeding_check")),
                        new TraceDetailResponse.TimelineItem("屠宰加工", rs.getString("slaughter_enterprise"), rs.getString("slaughter_code"), rs.getString("slaughter_time"), "屠宰加工，检疫结果" + rs.getString("slaughter_check")),
                        new TraceDetailResponse.TimelineItem("冷链批发", rs.getString("wholesale_enterprise"), rs.getString("wholesale_code"), rs.getString("wholesale_time"), "冷链运输，温度保持 " + rs.getString("cold_chain_temperature")),
                        new TraceDetailResponse.TimelineItem("零售上架", rs.getString("retail_enterprise"), rs.getString("retail_code"), rs.getString("retail_time"), rs.getString("shop_name") + " 上架销售，系统生成溯源码")
                )
        ), traceCode);
    }

    private BatchRecord createBreedingBatch(BatchCreateRequest request) {
        Long enterpriseId = findOrCreateEnterprise(request.enterprise(), "BREEDING");
        jdbcTemplate.update("""
                INSERT INTO breeding_batch
                  (batch_code, enterprise_id, animal_type, product_name, out_date, quantity, quarantine_result, status)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                """, request.code(), enterpriseId, request.product(), request.product(), request.date(), request.quantity(),
                request.check(), statusFromNext(request.next()));
        return findBatchByCode("breeding", request.code());
    }

    private BatchRecord createSlaughterBatch(BatchCreateRequest request) {
        Long enterpriseId = findOrCreateEnterprise(request.enterprise(), "SLAUGHTER");
        jdbcTemplate.update("""
                INSERT INTO slaughter_batch
                  (batch_code, breeding_batch_id, enterprise_id, product_name, slaughter_time, quantity, quarantine_result, status)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                """, request.code(), findBatchId("breeding", request.upstreamCode()), enterpriseId, request.product(),
                dateTime(request.date()), request.quantity(), request.check(), statusFromNext(request.next()));
        return findBatchByCode("slaughter", request.code());
    }

    private BatchRecord createWholesaleBatch(BatchCreateRequest request) {
        Long enterpriseId = findOrCreateEnterprise(request.enterprise(), "WHOLESALE");
        jdbcTemplate.update("""
                INSERT INTO wholesale_batch
                  (batch_code, slaughter_batch_id, enterprise_id, product_name, inbound_time, outbound_time,
                   quantity, cold_chain_temperature, status)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
                """, request.code(), findBatchId("slaughter", request.upstreamCode()), enterpriseId, request.product(),
                dateTime(request.date()), dateTime(request.date()), request.quantity(), request.check(),
                statusFromNext(request.next()));
        return findBatchByCode("wholesale", request.code());
    }

    private BatchRecord createRetailBatch(BatchCreateRequest request) {
        Long enterpriseId = findOrCreateEnterprise(request.enterprise(), "RETAIL");
        jdbcTemplate.update("""
                INSERT INTO retail_batch
                  (batch_code, wholesale_batch_id, enterprise_id, product_name, shelf_time, quantity, shelf_life, status)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                """, request.code(), findBatchId("wholesale", request.upstreamCode()), enterpriseId, request.product(),
                dateTime(request.date()), request.quantity(), request.check(), statusFromNext(request.next()));
        return findBatchByCode("retail", request.code());
    }

    private BatchRecord findBatchByCode(String type, String code) {
        return listBatches(type).stream()
                .filter(item -> item.code().equals(code))
                .findFirst()
                .orElseThrow();
    }

    private boolean batchExists(String type, String code) {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM " + tableName(type) + " WHERE batch_code = ?",
                Integer.class,
                code
        );
        return count != null && count > 0;
    }

    private Long findBatchId(String type, String code) {
        if (code == null || code.isBlank()) {
            throw new IllegalArgumentException("缺少上游批号");
        }
        return jdbcTemplate.queryForObject(
                "SELECT id FROM " + tableName(type) + " WHERE batch_code = ? AND status <> 'VOID'",
                Long.class,
                code
        );
    }

    private Long findOrCreateEnterprise(String name, String type) {
        List<Long> ids = jdbcTemplate.query(
                "SELECT id FROM enterprise WHERE name = ? LIMIT 1",
                (rs, rowNum) -> rs.getLong("id"),
                name
        );
        if (!ids.isEmpty()) {
            return ids.get(0);
        }

        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(
                    "INSERT INTO enterprise (name, type, status) VALUES (?, ?, 'ENABLED')",
                    Statement.RETURN_GENERATED_KEYS
            );
            ps.setString(1, name);
            ps.setString(2, type);
            return ps;
        }, keyHolder);
        Number key = keyHolder.getKey();
        if (key == null) {
            throw new IllegalStateException("企业创建失败");
        }
        return key.longValue();
    }

    private String tableName(String type) {
        return switch (type) {
            case "breeding" -> "breeding_batch";
            case "slaughter" -> "slaughter_batch";
            case "wholesale" -> "wholesale_batch";
            case "retail" -> "retail_batch";
            default -> throw new IllegalArgumentException("未知批次类型");
        };
    }

    private String enterpriseType(String type) {
        return switch (type) {
            case "breeding" -> "BREEDING";
            case "slaughter" -> "SLAUGHTER";
            case "wholesale" -> "WHOLESALE";
            case "retail" -> "RETAIL";
            default -> "BREEDING";
        };
    }

    private String statusFromNext(String next) {
        return next != null && (next.contains("已") || next.contains("生成")) ? "FLOWED" : "ACTIVE";
    }

    private String batchNext(String type, String status) {
        if ("FLOWED".equals(status)) {
            return switch (type) {
                case "breeding" -> "已流转";
                case "slaughter" -> "已批发";
                case "wholesale" -> "已零售";
                case "retail" -> "已生成溯源码";
                default -> "已完成";
            };
        }
        return switch (type) {
            case "breeding" -> "待屠宰";
            case "slaughter" -> "待批发";
            case "wholesale" -> "待零售";
            case "retail" -> "待生成";
            default -> "待处理";
        };
    }

    private String enterpriseTypeLabel(String type) {
        return switch (type) {
            case "BREEDING" -> "养殖企业";
            case "SLAUGHTER" -> "屠宰企业";
            case "WHOLESALE" -> "批发商";
            case "RETAIL" -> "零售商";
            default -> type;
        };
    }

    private String statusLabel(String status) {
        return "ENABLED".equals(status) ? "启用" : "停用";
    }

    private String traceStatusLabel(String status) {
        return "NORMAL".equals(status) ? "正常" : "作废";
    }

    private String firstDate(String first, String second) {
        return first != null ? first : second;
    }

    private String dateTime(String date) {
        if (date == null || date.isBlank()) {
            return java.time.LocalDate.now() + " 00:00:00";
        }
        return date.length() <= 10 ? date + " 00:00:00" : date;
    }
}
