package com.ll.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ll.entity.BehaviorConstraint;
import com.ll.service.BehaviorConstraintService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 行为约束管理控制器
 *
 * 功能说明:
 * - 行为约束CRUD操作的REST API
 * - 约束规则管理接口
 * - 违规监控和告警接口
 * - 统一响应格式
 *
 * API路径: /api/constraints
 *
 * 作者: quanleilei
 * 创建日期: 2026-04-20
 */
@Slf4j
@RestController
@RequestMapping("/constraints")
public class BehaviorConstraintController {

    private final BehaviorConstraintService constraintService;

    public BehaviorConstraintController(BehaviorConstraintService constraintService) {
        this.constraintService = constraintService;
    }

    /**
     * 创建行为约束
     */
    @PostMapping
    public ResponseEntity<Map<String, Object>> createConstraint(@Valid @RequestBody BehaviorConstraint constraint) {
        Map<String, Object> response = new HashMap<>();

        try {
            BehaviorConstraint created = constraintService.createConstraint(constraint);
            response.put("success", true);
            response.put("message", "行为约束创建成功");
            response.put("data", created);

            log.info("创建行为约束成功: {}", constraint.getConstraintName());
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "创建行为约束失败: " + e.getMessage());

            log.error("创建行为约束失败: {}", e.getMessage());
        }

        return ResponseEntity.ok(response);
    }

    /**
     * 更新行为约束
     */
    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> updateConstraint(@PathVariable Long id, @Valid @RequestBody BehaviorConstraint constraint) {
        Map<String, Object> response = new HashMap<>();

        try {
            constraint.setId(id);
            BehaviorConstraint updated = constraintService.updateConstraint(constraint);
            response.put("success", true);
            response.put("message", "行为约束更新成功");
            response.put("data", updated);

            log.info("更新行为约束成功: {}", constraint.getConstraintName());
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "更新行为约束失败: " + e.getMessage());

            log.error("更新行为约束失败: {}", e.getMessage());
        }

        return ResponseEntity.ok(response);
    }

    /**
     * 删除行为约束
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> deleteConstraint(@PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();

        try {
            constraintService.deleteConstraint(id);
            response.put("success", true);
            response.put("message", "行为约束删除成功");

            log.info("删除行为约束成功: constraintId={}", id);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "删除行为约束失败: " + e.getMessage());

            log.error("删除行为约束失败: {}", e.getMessage());
        }

        return ResponseEntity.ok(response);
    }

    /**
     * 启用约束
     */
    @PostMapping("/{id}/enable")
    public ResponseEntity<Map<String, Object>> enableConstraint(@PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();

        try {
            constraintService.enableConstraint(id);
            response.put("success", true);
            response.put("message", "行为约束启用成功");

            log.info("启用行为约束成功: constraintId={}", id);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "启用行为约束失败: " + e.getMessage());

            log.error("启用行为约束失败: {}", e.getMessage());
        }

        return ResponseEntity.ok(response);
    }

    /**
     * 停用约束
     */
    @PostMapping("/{id}/disable")
    public ResponseEntity<Map<String, Object>> disableConstraint(@PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();

        try {
            constraintService.disableConstraint(id);
            response.put("success", true);
            response.put("message", "行为约束停用成功");

            log.info("停用行为约束成功: constraintId={}", id);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "停用行为约束失败: " + e.getMessage());

            log.error("停用行为约束失败: {}", e.getMessage());
        }

        return ResponseEntity.ok(response);
    }

    /**
     * 记录违规
     */
    @PostMapping("/{id}/violation")
    public ResponseEntity<Map<String, Object>> recordViolation(@PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();

        try {
            constraintService.recordViolation(id);
            response.put("success", true);
            response.put("message", "违规记录成功");

            log.info("记录违规成功: constraintId={}", id);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "记录违规失败: " + e.getMessage());

            log.error("记录违规失败: {}", e.getMessage());
        }

        return ResponseEntity.ok(response);
    }

    /**
     * 重置违规次数
     */
    @PostMapping("/{id}/reset-violations")
    public ResponseEntity<Map<String, Object>> resetViolationCount(@PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();

        try {
            constraintService.resetViolationCount(id);
            response.put("success", true);
            response.put("message", "违规次数重置成功");

            log.info("重置违规次数成功: constraintId={}", id);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "重置违规次数失败: " + e.getMessage());

            log.error("重置违规次数失败: {}", e.getMessage());
        }

        return ResponseEntity.ok(response);
    }

    /**
     * 获取约束详情
     */
    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getConstraintById(@PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();

        try {
            BehaviorConstraint constraint = constraintService.getById(id);
            if (constraint != null) {
                response.put("success", true);
                response.put("data", constraint);
            } else {
                response.put("success", false);
                response.put("message", "约束不存在");
            }
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "获取约束失败: " + e.getMessage());
        }

        return ResponseEntity.ok(response);
    }

    /**
     * 分页查询约束
     */
    @GetMapping
    public ResponseEntity<Map<String, Object>> searchConstraints(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String constraintType,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String targetModule,
            @RequestParam(required = false) String keyword) {

        Map<String, Object> response = new HashMap<>();

        try {
            Page<BehaviorConstraint> pageParam = new Page<>(page, size);
            IPage<BehaviorConstraint> constraintPage = constraintService.searchConstraints(pageParam, constraintType, status, targetModule, keyword);

            response.put("success", true);
            response.put("data", constraintPage.getRecords());
            response.put("total", constraintPage.getTotal());
            response.put("page", constraintPage.getCurrent());
            response.put("size", constraintPage.getSize());

            log.info("查询行为约束成功: page={}, size={}, total={}", page, size, constraintPage.getTotal());
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "查询行为约束失败: " + e.getMessage());

            log.error("查询行为约束失败: {}", e.getMessage());
        }

        return ResponseEntity.ok(response);
    }

    /**
     * 获取启用的约束
     */
    @GetMapping("/enabled")
    public ResponseEntity<Map<String, Object>> getEnabledConstraints() {
        Map<String, Object> response = new HashMap<>();

        try {
            List<BehaviorConstraint> constraints = constraintService.getEnabledConstraints();
            response.put("success", true);
            response.put("data", constraints);

            log.info("获取启用约束成功: count={}", constraints.size());
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "获取启用约束失败: " + e.getMessage());

            log.error("获取启用约束失败: {}", e.getMessage());
        }

        return ResponseEntity.ok(response);
    }

    /**
     * 获取需要告警的约束
     */
    @GetMapping("/alert")
    public ResponseEntity<Map<String, Object>> getAlertConstraints() {
        Map<String, Object> response = new HashMap<>();

        try {
            List<BehaviorConstraint> constraints = constraintService.getAlertConstraints();
            response.put("success", true);
            response.put("data", constraints);

            log.info("获取告警约束成功: count={}", constraints.size());
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "获取告警约束失败: " + e.getMessage());

            log.error("获取告警约束失败: {}", e.getMessage());
        }

        return ResponseEntity.ok(response);
    }

    /**
     * 获取约束统计
     */
    @GetMapping("/statistics")
    public ResponseEntity<Map<String, Object>> getConstraintStatistics() {
        Map<String, Object> response = new HashMap<>();

        try {
            BehaviorConstraintService.ConstraintStatistics statistics = constraintService.getConstraintStatistics();
            response.put("success", true);
            response.put("data", statistics);

            log.info("获取约束统计成功");
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "获取约束统计失败: " + e.getMessage());

            log.error("获取约束统计失败: {}", e.getMessage());
        }

        return ResponseEntity.ok(response);
    }
}