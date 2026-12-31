package com.ll.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ll.entity.RiskRecord;
import com.ll.repository.RiskRecordRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * 风险记录服务类
 *
 * 功能说明:
 * - 风险记录业务逻辑处理
 * - 风险评估和等级管理
 * - 风险应对措施跟踪
 * - 风险状态变更管理
 *
 * 作者: quanleilei
 * 创建日期: 2026-04-20
 */
@Slf4j
@Service
public class RiskRecordService extends ServiceImpl<RiskRecordRepository, RiskRecord> {

    /**
     * 创建风险记录
     *
     * @param risk 风险对象
     * @return 创建的风险
     */
    @Transactional(rollbackFor = Exception.class)
    public RiskRecord createRisk(RiskRecord risk) {
        // 检查风险编号是否已存在
        if (baseMapper.existsByRiskCode(risk.getRiskCode())) {
            throw new RuntimeException("风险编号已存在: " + risk.getRiskCode());
        }

        // 自动计算风险评分
        if (risk.getProbability() != null && risk.getImpactDegree() != null) {
            risk.calculateRiskScore();
        }

        // 设置默认值
        if (!StringUtils.hasText(risk.getStatus())) {
            risk.setStatus("OPEN");
        }

        if (risk.getDeleted() == null) {
            risk.setDeleted(0);
        }

        if (risk.getIdentifiedDate() == null) {
            risk.setIdentifiedDate(LocalDate.now());
        }

        // 保存风险
        baseMapper.insert(risk);

        log.info("创建风险记录成功: {}", risk.getRiskName());
        return risk;
    }

    /**
     * 更新风险记录
     *
     * @param risk 风险对象
     * @return 更新的风险
     */
    @Transactional(rollbackFor = Exception.class)
    public RiskRecord updateRisk(RiskRecord risk) {
        // 检查风险是否存在
        RiskRecord existingRisk = baseMapper.selectById(risk.getId());
        if (existingRisk == null) {
            throw new RuntimeException("风险不存在: " + risk.getId());
        }

        // 检查风险编号是否被其他风险使用
        RiskRecord riskWithSameCode = baseMapper.findByRiskCode(risk.getRiskCode());
        if (riskWithSameCode != null && !riskWithSameCode.getId().equals(risk.getId())) {
            throw new RuntimeException("风险编号已被使用: " + risk.getRiskCode());
        }

        // 重新计算风险评分
        if (risk.getProbability() != null && risk.getImpactDegree() != null) {
            risk.calculateRiskScore();
        }

        // 更新风险
        baseMapper.updateById(risk);

        log.info("更新风险记录成功: {}", risk.getRiskName());
        return risk;
    }

    /**
     * 删除风险记录（逻辑删除）
     *
     * @param riskId 风险ID
     */
    @Transactional(rollbackFor = Exception.class)
    public void deleteRisk(Long riskId) {
        RiskRecord risk = baseMapper.selectById(riskId);
        if (risk == null) {
            throw new RuntimeException("风险不存在: " + riskId);
        }

        // 不允许删除未关闭的风险
        if (!risk.isClosed()) {
            throw new RuntimeException("不能删除未关闭的风险，请先关闭");
        }

        // 逻辑删除
        baseMapper.deleteById(riskId);

        log.info("删除风险记录成功: {}", risk.getRiskName());
    }

    /**
     * 关闭风险
     *
     * @param riskId 风险ID
     */
    @Transactional(rollbackFor = Exception.class)
    public void closeRisk(Long riskId) {
        RiskRecord risk = baseMapper.selectById(riskId);
        if (risk == null) {
            throw new RuntimeException("风险不存在: " + riskId);
        }

        // 关闭风险
        risk.close();
        baseMapper.updateById(risk);

        log.info("关闭风险成功: {}", risk.getRiskName());
    }

    /**
     * 开始处理风险
     *
     * @param riskId 风险ID
     */
    @Transactional(rollbackFor = Exception.class)
    public void startMitigation(Long riskId) {
        RiskRecord risk = baseMapper.selectById(riskId);
        if (risk == null) {
            throw new RuntimeException("风险不存在: " + riskId);
        }

        // 开始处理
        risk.startMitigation();
        baseMapper.updateById(risk);

        log.info("开始处理风险: {}", risk.getRiskName());
    }

    /**
     * 重新打开风险
     *
     * @param riskId 风险ID
     */
    @Transactional(rollbackFor = Exception.class)
    public void reopenRisk(Long riskId) {
        RiskRecord risk = baseMapper.selectById(riskId);
        if (risk == null) {
            throw new RuntimeException("风险不存在: " + riskId);
        }

        // 重新打开
        risk.reopen();
        baseMapper.updateById(risk);

        log.info("重新打开风险: {}", risk.getRiskName());
    }

    /**
     * 根据风险编号查询风险
     *
     * @param riskCode 风险编号
     * @return 风险对象
     */
    public RiskRecord getRiskByCode(String riskCode) {
        return baseMapper.findByRiskCode(riskCode);
    }

    /**
     * 根据风险等级查询风险列表
     *
     * @param riskLevel 风险等级
     * @return 风险列表
     */
    public List<RiskRecord> getRisksByLevel(String riskLevel) {
        return baseMapper.findByRiskLevel(riskLevel);
    }

    /**
     * 根据状态查询风险列表
     *
     * @param status 状态
     * @return 风险列表
     */
    public List<RiskRecord> getRisksByStatus(String status) {
        return baseMapper.findByStatus(status);
    }

    /**
     * 根据责任人查询风险列表
     *
     * @param ownerId 责任人ID
     * @return 风险列表
     */
    public List<RiskRecord> getRisksByOwner(Long ownerId) {
        return baseMapper.findByOwnerId(ownerId);
    }

    /**
     * 查询需要紧急处理的风险
     *
     * @return 需要紧急处理的风险列表
     */
    public List<RiskRecord> getUrgentRisks() {
        return baseMapper.findUrgentRisks();
    }

    /**
     * 查询超期未关闭的风险
     *
     * @return 超期风险列表
     */
    public List<RiskRecord> getOverdueRisks() {
        return baseMapper.findOverdueRisks(LocalDate.now());
    }

    /**
     * 分页查询风险记录
     *
     * @param page 分页对象
     * @param riskLevel 风险等级 (可选)
     * @param status 状态 (可选)
     * @param ownerId 责任人ID (可选)
     * @param keyword 关键词搜索 (可选)
     * @return 分页结果
     */
    public IPage<RiskRecord> searchRisks(Page<RiskRecord> page,
                                        String riskLevel,
                                        String status,
                                        Long ownerId,
                                        String keyword) {
        return baseMapper.searchRisks(page, riskLevel, status, ownerId, keyword);
    }

    /**
     * 风险统计信息
     *
     * @return 统计信息
     */
    public RiskStatistics getRiskStatistics() {
        RiskStatistics stats = new RiskStatistics();

        // 总风险数
        long totalRisks = baseMapper.selectCount(null);
        stats.setTotalRisks(totalRisks);

        // 按等级统计
        stats.setCriticalRisks(baseMapper.selectCount(
            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<RiskRecord>()
                .eq(RiskRecord::getRiskLevel, "CRITICAL")
                .ne(RiskRecord::getStatus, "CLOSED")
        ));

        stats.setHighRisks(baseMapper.selectCount(
            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<RiskRecord>()
                .eq(RiskRecord::getRiskLevel, "HIGH")
                .ne(RiskRecord::getStatus, "CLOSED")
        ));

        stats.setMediumRisks(baseMapper.selectCount(
            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<RiskRecord>()
                .eq(RiskRecord::getRiskLevel, "MEDIUM")
                .ne(RiskRecord::getStatus, "CLOSED")
        ));

        stats.setLowRisks(baseMapper.selectCount(
            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<RiskRecord>()
                .eq(RiskRecord::getRiskLevel, "LOW")
                .ne(RiskRecord::getStatus, "CLOSED")
        ));

        // 按状态统计
        stats.setOpenRisks(baseMapper.selectCount(
            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<RiskRecord>()
                .eq(RiskRecord::getStatus, "OPEN")
        ));

        stats.setClosedRisks(baseMapper.selectCount(
            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<RiskRecord>()
                .eq(RiskRecord::getStatus, "CLOSED")
        ));

        stats.setMitigatingRisks(baseMapper.selectCount(
            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<RiskRecord>()
                .eq(RiskRecord::getStatus, "MITIGATING")
        ));

        // 超期风险
        stats.setOverdueRisks(getOverdueRisks().size());

        return stats;
    }

    /**
     * 风险统计信息类
     */
    public static class RiskStatistics {
        private long totalRisks;         // 总风险数
        private long criticalRisks;      // 严重风险数
        private long highRisks;          // 高风险数
        private long mediumRisks;        // 中风险数
        private long lowRisks;           // 低风险数
        private long openRisks;          // 未处理风险数
        private long closedRisks;       // 已关闭风险数
        private long mitigatingRisks;    // 处理中风险数
        private long overdueRisks;      // 超期风险数

        // Getters and Setters
        public long getTotalRisks() { return totalRisks; }
        public void setTotalRisks(long totalRisks) { this.totalRisks = totalRisks; }

        public long getCriticalRisks() { return criticalRisks; }
        public void setCriticalRisks(long criticalRisks) { this.criticalRisks = criticalRisks; }

        public long getHighRisks() { return highRisks; }
        public void setHighRisks(long highRisks) { this.highRisks = highRisks; }

        public long getMediumRisks() { return mediumRisks; }
        public void setMediumRisks(long mediumRisks) { this.mediumRisks = mediumRisks; }

        public long getLowRisks() { return lowRisks; }
        public void setLowRisks(long lowRisks) { this.lowRisks = lowRisks; }

        public long getOpenRisks() { return openRisks; }
        public void setOpenRisks(long openRisks) { this.openRisks = openRisks; }

        public long getClosedRisks() { return closedRisks; }
        public void setClosedRisks(long closedRisks) { this.closedRisks = closedRisks; }

        public long getMitigatingRisks() { return mitigatingRisks; }
        public void setMitigatingRisks(long mitigatingRisks) { this.mitigatingRisks = mitigatingRisks; }

        public long getOverdueRisks() { return overdueRisks; }
        public void setOverdueRisks(long overdueRisks) { this.overdueRisks = overdueRisks; }
    }
}