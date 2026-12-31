package com.ll.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ll.entity.WorkflowPolicy;
import com.ll.service.WorkflowPolicyService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 流程策略管理控制器
 *
 * 功能说明:
 * - 流程策略CRUD操作的REST API
 * - 流程策略发布管理接口
 * - 流程策略版本控制接口
 * - 统一响应格式
 *
 * API路径: /api/policies
 *
 * 作者: quanleilei
 * 创建日期: 2026-04-20
 */
@Slf4j
@RestController
@RequestMapping("/policies")
public class WorkflowPolicyController {

    private final WorkflowPolicyService policyService;

    public WorkflowPolicyController(WorkflowPolicyService policyService) {
        this.policyService = policyService;
    }

    /**
     * 创建流程策略
     *
     * POST /api/policies
     *
     * @param policy 策略对象
     * @return 创建结果
     */
    @PostMapping
    public ResponseEntity<Map<String, Object>> createPolicy(@Valid @RequestBody WorkflowPolicy policy) {
        Map<String, Object> response = new HashMap<>();

        try {
            WorkflowPolicy createdPolicy = policyService.createPolicy(policy);
            response.put("success", true);
            response.put("message", "流程策略创建成功");
            response.put("data", createdPolicy);

            log.info("创建流程策略成功: {}", policy.getPolicyName());
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "创建流程策略失败: " + e.getMessage());

            log.error("创建流程策略失败: {}", e.getMessage());
        }

        return ResponseEntity.ok(response);
    }

    /**
     * 更新流程策略
     *
     * PUT /api/policies/{id}
     *
     * @param id 策略ID
     * @param policy 策略对象
     * @return 更新结果
     */
    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> updatePolicy(@PathVariable Long id, @Valid @RequestBody WorkflowPolicy policy) {
        Map<String, Object> response = new HashMap<>();

        try {
            policy.setId(id);
            WorkflowPolicy updatedPolicy = policyService.updatePolicy(policy);
            response.put("success", true);
            response.put("message", "流程策略更新成功");
            response.put("data", updatedPolicy);

            log.info("更新流程策略成功: {}", policy.getPolicyName());
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "更新流程策略失败: " + e.getMessage());

            log.error("更新流程策略失败: {}", e.getMessage());
        }

        return ResponseEntity.ok(response);
    }

    /**
     * 删除流程策略
     *
     * DELETE /api/policies/{id}
     *
     * @param id 策略ID
     * @return 删除结果
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> deletePolicy(@PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();

        try {
            policyService.deletePolicy(id);
            response.put("success", true);
            response.put("message", "流程策略删除成功");

            log.info("删除流程策略成功: policyId={}", id);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "删除流程策略失败: " + e.getMessage());

            log.error("删除流程策略失败: {}", e.getMessage());
        }

        return ResponseEntity.ok(response);
    }

    /**
     * 发布流程策略
     *
     * POST /api/policies/{id}/publish
     *
     * @param id 策略ID
     * @return 发布结果
     */
    @PostMapping("/{id}/publish")
    public ResponseEntity<Map<String, Object>> publishPolicy(@PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();

        try {
            policyService.publishPolicy(id);
            response.put("success", true);
            response.put("message", "流程策略发布成功");

            log.info("发布流程策略成功: policyId={}", id);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "发布流程策略失败: " + e.getMessage());

            log.error("发布流程策略失败: {}", e.getMessage());
        }

        return ResponseEntity.ok(response);
    }

    /**
     * 停用流程策略
     *
     * POST /api/policies/{id}/disable
     *
     * @param id 策略ID
     * @return 停用结果
     */
    @PostMapping("/{id}/disable")
    public ResponseEntity<Map<String, Object>> disablePolicy(@PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();

        try {
            policyService.disablePolicy(id);
            response.put("success", true);
            response.put("message", "流程策略停用成功");

            log.info("停用流程策略成功: policyId={}", id);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "停用流程策略失败: " + e.getMessage());

            log.error("停用流程策略失败: {}", e.getMessage());
        }

        return ResponseEntity.ok(response);
    }

    /**
     * 升级策略版本
     *
     * POST /api/policies/{id}/upgrade
     *
     * @param id 策略ID
     * @return 新版本策略
     */
    @PostMapping("/{id}/upgrade")
    public ResponseEntity<Map<String, Object>> upgradePolicyVersion(@PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();

        try {
            WorkflowPolicy newVersion = policyService.upgradePolicyVersion(id);
            response.put("success", true);
            response.put("message", "策略版本升级成功");
            response.put("data", newVersion);

            log.info("升级策略版本成功: policyId={}", id);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "升级策略版本失败: " + e.getMessage());

            log.error("升级策略版本失败: {}", e.getMessage());
        }

        return ResponseEntity.ok(response);
    }

    /**
     * 获取策略详情
     *
     * GET /api/policies/{id}
     *
     * @param id 策略ID
     * @return 策略详情
     */
    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getPolicyById(@PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();

        try {
            WorkflowPolicy policy = policyService.getById(id);
            if (policy != null) {
                response.put("success", true);
                response.put("data", policy);
            } else {
                response.put("success", false);
                response.put("message", "策略不存在");
            }
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "获取策略失败: " + e.getMessage());
        }

        return ResponseEntity.ok(response);
    }

    /**
     * 分页查询流程策略
     *
     * GET /api/policies?page={page}&size={size}&policyType={policyType}&status={status}&keyword={keyword}
     *
     * @param page 页码
     * @param size 每页大小
     * @param policyType 策略类型
     * @param status 状态
     * @param keyword 关键词
     * @return 策略列表
     */
    @GetMapping
    public ResponseEntity<Map<String, Object>> searchPolicies(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String policyType,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String keyword) {

        Map<String, Object> response = new HashMap<>();

        try {
            Page<WorkflowPolicy> pageParam = new Page<>(page, size);
            IPage<WorkflowPolicy> policyPage = policyService.searchPolicies(pageParam, policyType, status, keyword);

            response.put("success", true);
            response.put("data", policyPage.getRecords());
            response.put("total", policyPage.getTotal());
            response.put("page", policyPage.getCurrent());
            response.put("size", policyPage.getSize());
            response.put("pages", policyPage.getPages());

            log.info("查询流程策略列表成功: page={}, size={}, total={}", page, size, policyPage.getTotal());
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "查询流程策略失败: " + e.getMessage());

            log.error("查询流程策略失败: {}", e.getMessage());
        }

        return ResponseEntity.ok(response);
    }

    /**
     * 获取已发布的有效策略
     *
     * GET /api/policies/active
     *
     * @return 有效策略列表
     */
    @GetMapping("/active")
    public ResponseEntity<Map<String, Object>> getActivePolicies() {
        Map<String, Object> response = new HashMap<>();

        try {
            List<WorkflowPolicy> policies = policyService.getActivePolicies();
            response.put("success", true);
            response.put("data", policies);

            log.info("获取有效策略成功: count={}", policies.size());
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "获取有效策略失败: " + e.getMessage());

            log.error("获取有效策略失败: {}", e.getMessage());
        }

        return ResponseEntity.ok(response);
    }
}