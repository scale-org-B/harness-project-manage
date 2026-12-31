package com.ll.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ll.entity.WorkflowPolicy;
import com.ll.repository.WorkflowPolicyRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 流程策略服务类
 *
 * 功能说明:
 * - 流程策略业务逻辑处理
 * - 流程策略CRUD操作
 * - 流程策略发布管理
 * - 流程策略版本控制
 *
 * 作者: quanleilei
 * 创建日期: 2026-04-20
 */
@Slf4j
@Service
public class WorkflowPolicyService extends ServiceImpl<WorkflowPolicyRepository, WorkflowPolicy> {

    /**
     * 创建流程策略
     *
     * @param policy 策略对象
     * @return 创建的策略
     */
    @Transactional(rollbackFor = Exception.class)
    public WorkflowPolicy createPolicy(WorkflowPolicy policy) {
        // 检查策略编码是否已存在
        if (baseMapper.existsByPolicyCode(policy.getPolicyCode())) {
            throw new RuntimeException("策略编码已存在: " + policy.getPolicyCode());
        }

        // 设置默认值
        if (!StringUtils.hasText(policy.getVersion())) {
            policy.setVersion("1.0");
        }

        if (policy.getStatus() == null) {
            policy.setStatus(0); // 草稿状态
        }

        if (policy.getPriority() == null) {
            policy.setPriority(0);
        }

        if (policy.getDeleted() == null) {
            policy.setDeleted(0);
        }

        // 保存策略
        baseMapper.insert(policy);

        log.info("创建流程策略成功: {}", policy.getPolicyName());
        return policy;
    }

    /**
     * 更新流程策略
     *
     * @param policy 策略对象
     * @return 更新的策略
     */
    @Transactional(rollbackFor = Exception.class)
    public WorkflowPolicy updatePolicy(WorkflowPolicy policy) {
        // 检查策略是否存在
        WorkflowPolicy existingPolicy = baseMapper.selectById(policy.getId());
        if (existingPolicy == null) {
            throw new RuntimeException("策略不存在: " + policy.getId());
        }

        // 检查策略编码是否被其他策略使用
        WorkflowPolicy policyWithSameCode = baseMapper.findByPolicyCode(policy.getPolicyCode());
        if (policyWithSameCode != null && !policyWithSameCode.getId().equals(policy.getId())) {
            throw new RuntimeException("策略编码已被使用: " + policy.getPolicyCode());
        }

        // 如果策略已发布，不允许修改关键信息
        if (existingPolicy.isPublished() && !existingPolicy.getPolicyCode().equals(policy.getPolicyCode())) {
            throw new RuntimeException("已发布的策略不允许修改策略编码");
        }

        // 更新策略
        baseMapper.updateById(policy);

        log.info("更新流程策略成功: {}", policy.getPolicyName());
        return policy;
    }

    /**
     * 删除流程策略（逻辑删除）
     *
     * @param policyId 策略ID
     */
    @Transactional(rollbackFor = Exception.class)
    public void deletePolicy(Long policyId) {
        WorkflowPolicy policy = baseMapper.selectById(policyId);
        if (policy == null) {
            throw new RuntimeException("策略不存在: " + policyId);
        }

        // 不允许删除已发布的策略
        if (policy.isPublished()) {
            throw new RuntimeException("不能删除已发布的策略，请先停用");
        }

        // 逻辑删除
        baseMapper.deleteById(policyId);

        log.info("删除流程策略成功: {}", policy.getPolicyName());
    }

    /**
     * 发布流程策略
     *
     * @param policyId 策略ID
     */
    @Transactional(rollbackFor = Exception.class)
    public void publishPolicy(Long policyId) {
        WorkflowPolicy policy = baseMapper.selectById(policyId);
        if (policy == null) {
            throw new RuntimeException("策略不存在: " + policyId);
        }

        // 设置生效时间
        if (policy.getEffectiveTime() == null) {
            policy.setEffectiveTime(LocalDateTime.now());
        }

        // 发布策略
        policy.publish();
        baseMapper.updateById(policy);

        log.info("发布流程策略成功: {}", policy.getPolicyName());
    }

    /**
     * 停用流程策略
     *
     * @param policyId 策略ID
     */
    @Transactional(rollbackFor = Exception.class)
    public void disablePolicy(Long policyId) {
        WorkflowPolicy policy = baseMapper.selectById(policyId);
        if (policy == null) {
            throw new RuntimeException("策略不存在: " + policyId);
        }

        // 停用策略
        policy.disable();
        baseMapper.updateById(policy);

        log.info("停用流程策略成功: {}", policy.getPolicyName());
    }

    /**
     * 根据策略编码查询策略
     *
     * @param policyCode 策略编码
     * @return 策略对象
     */
    public WorkflowPolicy getPolicyByCode(String policyCode) {
        return baseMapper.findByPolicyCode(policyCode);
    }

    /**
     * 根据策略类型查询策略列表
     *
     * @param policyType 策略类型
     * @return 策略列表
     */
    public List<WorkflowPolicy> getPoliciesByType(String policyType) {
        return baseMapper.findByPolicyType(policyType);
    }

    /**
     * 查询已发布的有效策略
     *
     * @return 有效策略列表
     */
    public List<WorkflowPolicy> getActivePolicies() {
        List<WorkflowPolicy> policies = baseMapper.findActivePolicies();
        // 过滤出在有效期内的策略
        return policies.stream()
            .filter(WorkflowPolicy::isValid)
            .collect(java.util.stream.Collectors.toList());
    }

    /**
     * 分页查询策略
     *
     * @param page 分页对象
     * @param policyType 策略类型 (可选)
     * @param status 状态 (可选)
     * @param keyword 关键词搜索 (可选)
     * @return 分页结果
     */
    public IPage<WorkflowPolicy> searchPolicies(Page<WorkflowPolicy> page,
                                                 String policyType,
                                                 Integer status,
                                                 String keyword) {
        return baseMapper.searchPolicies(page, policyType, status, keyword);
    }

    /**
     * 升级策略版本
     *
     * @param policyId 策略ID
     * @return 新版本策略
     */
    @Transactional(rollbackFor = Exception.class)
    public WorkflowPolicy upgradePolicyVersion(Long policyId) {
        WorkflowPolicy existingPolicy = baseMapper.selectById(policyId);
        if (existingPolicy == null) {
            throw new RuntimeException("策略不存在: " + policyId);
        }

        // 停用旧版本
        if (existingPolicy.isPublished()) {
            existingPolicy.disable();
            baseMapper.updateById(existingPolicy);
        }

        // 创建新版本
        WorkflowPolicy newPolicy = new WorkflowPolicy();
        newPolicy.setPolicyName(existingPolicy.getPolicyName());
        newPolicy.setPolicyCode(existingPolicy.getPolicyCode());
        newPolicy.setPolicyType(existingPolicy.getPolicyType());
        newPolicy.setPolicyContent(existingPolicy.getPolicyContent());
        newPolicy.setVersion(incrementVersion(existingPolicy.getVersion()));
        newPolicy.setStatus(0); // 草稿状态
        newPolicy.setPriority(existingPolicy.getPriority());
        newPolicy.setCreatorId(existingPolicy.getCreatorId());
        newPolicy.setRemark(existingPolicy.getRemark());

        baseMapper.insert(newPolicy);

        log.info("升级策略版本成功: {} -> {}", existingPolicy.getVersion(), newPolicy.getVersion());
        return newPolicy;
    }

    /**
     * 递增版本号
     *
     * @param version 当前版本号
     * @return 递增后的版本号
     */
    private String incrementVersion(String version) {
        try {
            String[] parts = version.split("\\.");
            if (parts.length == 2) {
                int major = Integer.parseInt(parts[0]);
                int minor = Integer.parseInt(parts[1]);
                return major + "." + (minor + 1);
            }
        } catch (Exception e) {
            log.warn("版本号解析失败: {}", version);
        }
        return "1.0";
    }
}