package com.ll.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ll.entity.BehaviorConstraint;
import com.ll.repository.BehaviorConstraintRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * 行为约束服务类
 *
 * 功能说明:
 * - 行为约束业务逻辑处理
 * - 约束规则管理
 * - 违规行为监控
 * - 告警通知处理
 *
 * 作者: quanleilei
 * 创建日期: 2026-04-20
 */
@Slf4j
@Service
public class BehaviorConstraintService extends ServiceImpl<BehaviorConstraintRepository, BehaviorConstraint> {

    /**
     * 创建行为约束
     *
     * @param constraint 约束对象
     * @return 创建的约束
     */
    @Transactional(rollbackFor = Exception.class)
    public BehaviorConstraint createConstraint(BehaviorConstraint constraint) {
        // 检查约束编码是否已存在
        if (baseMapper.existsByConstraintCode(constraint.getConstraintCode())) {
            throw new RuntimeException("约束编码已存在: " + constraint.getConstraintCode());
        }

        // 设置默认值
        if (constraint.getStatus() == null) {
            constraint.setStatus(1); // 默认启用
        }

        if (constraint.getViolationCount() == null) {
            constraint.setViolationCount(0);
        }

        if (constraint.getDeleted() == null) {
            constraint.setDeleted(0);
        }

        // 保存约束
        baseMapper.insert(constraint);

        log.info("创建行为约束成功: {}", constraint.getConstraintName());
        return constraint;
    }

    /**
     * 更新行为约束
     *
     * @param constraint 约束对象
     * @return 更新的约束
     */
    @Transactional(rollbackFor = Exception.class)
    public BehaviorConstraint updateConstraint(BehaviorConstraint constraint) {
        // 检查约束是否存在
        BehaviorConstraint existingConstraint = baseMapper.selectById(constraint.getId());
        if (existingConstraint == null) {
            throw new RuntimeException("约束不存在: " + constraint.getId());
        }

        // 检查约束编码是否被其他约束使用
        BehaviorConstraint constraintWithSameCode = baseMapper.findByConstraintCode(constraint.getConstraintCode());
        if (constraintWithSameCode != null && !constraintWithSameCode.getId().equals(constraint.getId())) {
            throw new RuntimeException("约束编码已被使用: " + constraint.getConstraintCode());
        }

        // 更新约束
        baseMapper.updateById(constraint);

        log.info("更新行为约束成功: {}", constraint.getConstraintName());
        return constraint;
    }

    /**
     * 删除行为约束（逻辑删除）
     *
     * @param constraintId 约束ID
     */
    @Transactional(rollbackFor = Exception.class)
    public void deleteConstraint(Long constraintId) {
        BehaviorConstraint constraint = baseMapper.selectById(constraintId);
        if (constraint == null) {
            throw new RuntimeException("约束不存在: " + constraintId);
        }

        // 逻辑删除
        baseMapper.deleteById(constraintId);

        log.info("删除行为约束成功: {}", constraint.getConstraintName());
    }

    /**
     * 启用约束
     *
     * @param constraintId 约束ID
     */
    @Transactional(rollbackFor = Exception.class)
    public void enableConstraint(Long constraintId) {
        BehaviorConstraint constraint = baseMapper.selectById(constraintId);
        if (constraint == null) {
            throw new RuntimeException("约束不存在: " + constraintId);
        }

        // 启用约束
        constraint.enable();
        baseMapper.updateById(constraint);

        log.info("启用行为约束成功: {}", constraint.getConstraintName());
    }

    /**
     * 停用约束
     *
     * @param constraintId 约束ID
     */
    @Transactional(rollbackFor = Exception.class)
    public void disableConstraint(Long constraintId) {
        BehaviorConstraint constraint = baseMapper.selectById(constraintId);
        if (constraint == null) {
            throw new RuntimeException("约束不存在: " + constraintId);
        }

        // 停用约束
        constraint.disable();
        baseMapper.updateById(constraint);

        log.info("停用行为约束成功: {}", constraint.getConstraintName());
    }

    /**
     * 记录违规并更新统计
     *
     * @param constraintId 约束ID
     */
    @Transactional(rollbackFor = Exception.class)
    public void recordViolation(Long constraintId) {
        BehaviorConstraint constraint = baseMapper.selectById(constraintId);
        if (constraint == null) {
            throw new RuntimeException("约束不存在: " + constraintId);
        }

        // 增加违规次数
        constraint.incrementViolation();
        baseMapper.updateById(constraint);

        log.warn("行为违规记录: constraint={}, violations={}",
                constraint.getConstraintName(), constraint.getViolationCount());

        // 检查是否需要告警
        if (constraint.needAlert()) {
            sendAlert(constraint);
        }
    }

    /**
     * 重置违规次数
     *
     * @param constraintId 约束ID
     */
    @Transactional(rollbackFor = Exception.class)
    public void resetViolationCount(Long constraintId) {
        BehaviorConstraint constraint = baseMapper.selectById(constraintId);
        if (constraint == null) {
            throw new RuntimeException("约束不存在: " + constraintId);
        }

        // 重置违规次数
        constraint.resetViolationCount();
        baseMapper.updateById(constraint);

        log.info("重置违规次数成功: {}", constraint.getConstraintName());
    }

    /**
     * 根据约束编码查询约束
     *
     * @param constraintCode 约束编码
     * @return 约束对象
     */
    public BehaviorConstraint getConstraintByCode(String constraintCode) {
        return baseMapper.findByConstraintCode(constraintCode);
    }

    /**
     * 根据约束类型查询约束列表
     *
     * @param constraintType 约束类型
     * @return 约束列表
     */
    public List<BehaviorConstraint> getConstraintsByType(String constraintType) {
        return baseMapper.findByConstraintType(constraintType);
    }

    /**
     * 查询启用的约束列表
     *
     * @return 启用的约束列表
     */
    public List<BehaviorConstraint> getEnabledConstraints() {
        return baseMapper.findEnabledConstraints();
    }

    /**
     * 根据目标模块查询约束列表
     *
     * @param targetModule 目标模块
     * @return 约束列表
     */
    public List<BehaviorConstraint> getConstraintsByModule(String targetModule) {
        return baseMapper.findByTargetModule(targetModule);
    }

    /**
     * 查询需要告警的约束
     *
     * @return 需要告警的约束列表
     */
    public List<BehaviorConstraint> getAlertConstraints() {
        return baseMapper.findAlertConstraints();
    }

    /**
     * 查询违规次数最多的约束
     *
     * @param limit 限制数量
     * @return 违规次数最多的约束列表
     */
    public List<BehaviorConstraint> getTopViolations(int limit) {
        return baseMapper.findTopViolations(limit);
    }

    /**
     * 分页查询约束
     *
     * @param page 分页对象
     * @param constraintType 约束类型 (可选)
     * @param status 状态 (可选)
     * @param targetModule 目标模块 (可选)
     * @param keyword 关键词搜索 (可选)
     * @return 分页结果
     */
    public IPage<BehaviorConstraint> searchConstraints(Page<BehaviorConstraint> page,
                                                        String constraintType,
                                                        Integer status,
                                                        String targetModule,
                                                        String keyword) {
        return baseMapper.searchConstraints(page, constraintType, status, targetModule, keyword);
    }

    /**
     * 发送告警通知
     *
     * @param constraint 约束对象
     */
    private void sendAlert(BehaviorConstraint constraint) {
        log.warn("发送行为约束告警: constraint={}, violations={}, action={}, recipients={}",
                constraint.getConstraintName(),
                constraint.getViolationCount(),
                constraint.getAlertAction(),
                constraint.getAlertRecipients());

        // TODO: 实现实际的告警发送逻辑
        // - 邮件告警
        // - 短信告警
        // - 系统通知
        // - 阻止操作

        if (constraint.needEmailAlert()) {
            // 发送邮件告警
            log.info("发送邮件告警: {}", constraint.getAlertRecipients());
        }

        if (constraint.needSmsAlert()) {
            // 发送短信告警
            log.info("发送短信告警: {}", constraint.getAlertRecipients());
        }

        if (constraint.shouldBlock()) {
            // 阻止操作
            log.warn("操作已被阻止，违反约束: {}", constraint.getConstraintName());
        }
    }

    /**
     * 约束统计信息
     *
     * @return 统计信息
     */
    public ConstraintStatistics getConstraintStatistics() {
        ConstraintStatistics stats = new ConstraintStatistics();

        // 总约束数
        long totalConstraints = baseMapper.selectCount(null);
        stats.setTotalConstraints(totalConstraints);

        // 启用的约束数
        long enabledConstraints = baseMapper.selectCount(
            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<BehaviorConstraint>()
                .eq(BehaviorConstraint::getStatus, 1)
        );
        stats.setEnabledConstraints(enabledConstraints);

        // 停用的约束数
        long disabledConstraints = baseMapper.selectCount(
            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<BehaviorConstraint>()
                .eq(BehaviorConstraint::getStatus, 0)
        );
        stats.setDisabledConstraints(disabledConstraints);

        // 需要告警的约束数
        stats.setAlertConstraints(getAlertConstraints().size());

        // 总违规次数
        List<BehaviorConstraint> allConstraints = baseMapper.selectList(null);
        int totalViolations = allConstraints.stream()
            .mapToInt(c -> c.getViolationCount() != null ? c.getViolationCount() : 0)
            .sum();
        stats.setTotalViolations(totalViolations);

        return stats;
    }

    /**
     * 约束统计信息类
     */
    public static class ConstraintStatistics {
        private long totalConstraints;      // 总约束数
        private long enabledConstraints;    // 启用的约束数
        private long disabledConstraints;   // 停用的约束数
        private long alertConstraints;      // 需要告警的约束数
        private int totalViolations;        // 总违规次数

        // Getters and Setters
        public long getTotalConstraints() { return totalConstraints; }
        public void setTotalConstraints(long totalConstraints) { this.totalConstraints = totalConstraints; }

        public long getEnabledConstraints() { return enabledConstraints; }
        public void setEnabledConstraints(long enabledConstraints) { this.enabledConstraints = enabledConstraints; }

        public long getDisabledConstraints() { return disabledConstraints; }
        public void setDisabledConstraints(long disabledConstraints) { this.disabledConstraints = disabledConstraints; }

        public long getAlertConstraints() { return alertConstraints; }
        public void setAlertConstraints(long alertConstraints) { this.alertConstraints = alertConstraints; }

        public int getTotalViolations() { return totalViolations; }
        public void setTotalViolations(int totalViolations) { this.totalViolations = totalViolations; }
    }
}