package com.ll.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ll.entity.RiskRecord;
import com.ll.service.RiskRecordService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 风险记录管理控制器
 *
 * 功能说明:
 * - 风险记录CRUD操作的REST API
 * - 风险状态管理接口
 * - 风险统计信息接口
 * - 统一响应格式
 *
 * API路径: /api/risks
 *
 * 作者: quanleilei
 * 创建日期: 2026-04-20
 */
@Slf4j
@RestController
@RequestMapping("/risks")
public class RiskRecordController {

    private final RiskRecordService riskService;

    public RiskRecordController(RiskRecordService riskService) {
        this.riskService = riskService;
    }

    /**
     * 创建风险记录
     */
    @PostMapping
    public ResponseEntity<Map<String, Object>> createRisk(@Valid @RequestBody RiskRecord risk) {
        Map<String, Object> response = new HashMap<>();

        try {
            RiskRecord createdRisk = riskService.createRisk(risk);
            response.put("success", true);
            response.put("message", "风险记录创建成功");
            response.put("data", createdRisk);

            log.info("创建风险记录成功: {}", risk.getRiskName());
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "创建风险记录失败: " + e.getMessage());

            log.error("创建风险记录失败: {}", e.getMessage());
        }

        return ResponseEntity.ok(response);
    }

    /**
     * 更新风险记录
     */
    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> updateRisk(@PathVariable Long id, @Valid @RequestBody RiskRecord risk) {
        Map<String, Object> response = new HashMap<>();

        try {
            risk.setId(id);
            RiskRecord updatedRisk = riskService.updateRisk(risk);
            response.put("success", true);
            response.put("message", "风险记录更新成功");
            response.put("data", updatedRisk);

            log.info("更新风险记录成功: {}", risk.getRiskName());
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "更新风险记录失败: " + e.getMessage());

            log.error("更新风险记录失败: {}", e.getMessage());
        }

        return ResponseEntity.ok(response);
    }

    /**
     * 删除风险记录
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> deleteRisk(@PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();

        try {
            riskService.deleteRisk(id);
            response.put("success", true);
            response.put("message", "风险记录删除成功");

            log.info("删除风险记录成功: riskId={}", id);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "删除风险记录失败: " + e.getMessage());

            log.error("删除风险记录失败: {}", e.getMessage());
        }

        return ResponseEntity.ok(response);
    }

    /**
     * 关闭风险
     */
    @PostMapping("/{id}/close")
    public ResponseEntity<Map<String, Object>> closeRisk(@PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();

        try {
            riskService.closeRisk(id);
            response.put("success", true);
            response.put("message", "风险关闭成功");

            log.info("关闭风险成功: riskId={}", id);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "关闭风险失败: " + e.getMessage());

            log.error("关闭风险失败: {}", e.getMessage());
        }

        return ResponseEntity.ok(response);
    }

    /**
     * 开始处理风险
     */
    @PostMapping("/{id}/start")
    public ResponseEntity<Map<String, Object>> startMitigation(@PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();

        try {
            riskService.startMitigation(id);
            response.put("success", true);
            response.put("message", "开始处理风险");

            log.info("开始处理风险: riskId={}", id);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "开始处理风险失败: " + e.getMessage());

            log.error("开始处理风险失败: {}", e.getMessage());
        }

        return ResponseEntity.ok(response);
    }

    /**
     * 重新打开风险
     */
    @PostMapping("/{id}/reopen")
    public ResponseEntity<Map<String, Object>> reopenRisk(@PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();

        try {
            riskService.reopenRisk(id);
            response.put("success", true);
            response.put("message", "风险重新打开成功");

            log.info("重新打开风险: riskId={}", id);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "重新打开风险失败: " + e.getMessage());

            log.error("重新打开风险失败: {}", e.getMessage());
        }

        return ResponseEntity.ok(response);
    }

    /**
     * 获取风险详情
     */
    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getRiskById(@PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();

        try {
            RiskRecord risk = riskService.getById(id);
            if (risk != null) {
                response.put("success", true);
                response.put("data", risk);
            } else {
                response.put("success", false);
                response.put("message", "风险不存在");
            }
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "获取风险失败: " + e.getMessage());
        }

        return ResponseEntity.ok(response);
    }

    /**
     * 分页查询风险记录
     */
    @GetMapping
    public ResponseEntity<Map<String, Object>> searchRisks(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String riskLevel,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Long ownerId,
            @RequestParam(required = false) String keyword) {

        Map<String, Object> response = new HashMap<>();

        try {
            Page<RiskRecord> pageParam = new Page<>(page, size);
            IPage<RiskRecord> riskPage = riskService.searchRisks(pageParam, riskLevel, status, ownerId, keyword);

            response.put("success", true);
            response.put("data", riskPage.getRecords());
            response.put("total", riskPage.getTotal());
            response.put("page", riskPage.getCurrent());
            response.put("size", riskPage.getSize());
            response.put("pages", riskPage.getPages());

            log.info("查询风险记录列表成功: page={}, size={}, total={}", page, size, riskPage.getTotal());
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "查询风险记录失败: " + e.getMessage());

            log.error("查询风险记录失败: {}", e.getMessage());
        }

        return ResponseEntity.ok(response);
    }

    /**
     * 获取需要紧急处理的风险
     */
    @GetMapping("/urgent")
    public ResponseEntity<Map<String, Object>> getUrgentRisks() {
        Map<String, Object> response = new HashMap<>();

        try {
            List<RiskRecord> risks = riskService.getUrgentRisks();
            response.put("success", true);
            response.put("data", risks);

            log.info("获取紧急风险成功: count={}", risks.size());
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "获取紧急风险失败: " + e.getMessage());

            log.error("获取紧急风险失败: {}", e.getMessage());
        }

        return ResponseEntity.ok(response);
    }

    /**
     * 获取超期风险
     */
    @GetMapping("/overdue")
    public ResponseEntity<Map<String, Object>> getOverdueRisks() {
        Map<String, Object> response = new HashMap<>();

        try {
            List<RiskRecord> risks = riskService.getOverdueRisks();
            response.put("success", true);
            response.put("data", risks);

            log.info("获取超期风险成功: count={}", risks.size());
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "获取超期风险失败: " + e.getMessage());

            log.error("获取超期风险失败: {}", e.getMessage());
        }

        return ResponseEntity.ok(response);
    }

    /**
     * 获取风险统计信息
     */
    @GetMapping("/statistics")
    public ResponseEntity<Map<String, Object>> getRiskStatistics() {
        Map<String, Object> response = new HashMap<>();

        try {
            RiskRecordService.RiskStatistics statistics = riskService.getRiskStatistics();
            response.put("success", true);
            response.put("data", statistics);

            log.info("获取风险统计成功");
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "获取风险统计失败: " + e.getMessage());

            log.error("获取风险统计失败: {}", e.getMessage());
        }

        return ResponseEntity.ok(response);
    }
}