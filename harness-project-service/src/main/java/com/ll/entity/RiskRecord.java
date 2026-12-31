package com.ll.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.persistence.*;
import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 风险记录实体类
 *
 * 功能说明:
 * - 风险识别和登记
 * - 风险评估和等级分类
 * - 风险应对措施跟踪
 * - 风险状态变更记录
 * - 支持风险量化分析
 *
 * 作者: quanleilei
 * 创建日期: 2026-04-20
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Entity
@Table(name = "risk_record")
public class RiskRecord implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 风险ID - 主键，自增长
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    /**
     * 风险名称 - 风险的描述性名称
     */
    @NotBlank(message = "风险名称不能为空")
    @Column(name = "risk_name", nullable = false, length = 200)
    private String riskName;

    /**
     * 风险编号 - 唯一标识，用于追踪
     * 格式: RISK_类别_序号，如 RISK_TECH_001
     */
    @NotBlank(message = "风险编号不能为空")
    @Column(name = "risk_code", nullable = false, unique = true, length = 50)
    private String riskCode;

    /**
     * 风险等级 - 风险的严重程度分级
     * LOW: 低风险 - 影响小，易处理
     * MEDIUM: 中风险 - 有一定影响，需要关注
     * HIGH: 高风险 - 影响大，优先处理
     * CRITICAL: 严重风险 - 可能造成重大损失，必须立即处理
     */
    @NotBlank(message = "风险等级不能为空")
    @Column(name = "risk_level", nullable = false, length = 20)
    private String riskLevel;

    /**
     * 风险类别 - 风险所属的分类
     * TECH: 技术风险 - 技术架构、性能、安全等
     * BUSINESS: 业务风险 - 业务流程、合规性等
     * SECURITY: 安全风险 - 数据泄露、权限等
     * COMPLIANCE: 合规风险 - 法规、标准等
     */
    @Column(name = "risk_category", length = 50)
    private String riskCategory;

    /**
     * 风险描述 - 详细描述风险的具体内容
     */
    @Column(name = "risk_description", columnDefinition = "TEXT")
    private String riskDescription;

    /**
     * 影响分析 - 分析风险可能造成的影响
     */
    @Column(name = "impact_analysis", columnDefinition = "TEXT")
    private String impactAnalysis;

    /**
     * 发生概率 - 风险发生的可能性等级
     * 1: 很低 - 几乎不可能发生
     * 2: 低 - 不太可能发生
     * 3: 中等 - 有可能发生
     * 4: 高 - 很可能发生
     * 5: 很高 - 几乎肯定发生
     */
    @Column(name = "probability")
    private Integer probability;

    /**
     * 影响程度 - 风险发生后的影响大小
     * 1: 很小 - 几乎无影响
     * 2: 小 - 轻微影响
     * 3: 中等 - 中度影响
     * 4: 大 - 严重影响
     * 5: 很大 - 灾难性影响
     */
    @Column(name = "impact_degree")
    private Integer impactDegree;

    /**
     * 风险评分 - 综合评分 = 概率 × 影响程度
     * 分值范围: 1-25
     * 1-5: 可接受
     * 6-12: 需关注
     * 13-25: 必须处理
     */
    @Column(name = "risk_score", precision = 5, scale = 2)
    private BigDecimal riskScore;

    /**
     * 应对措施计划 - 针对该风险的应对和缓解措施
     */
    @Column(name = "mitigation_plan", columnDefinition = "TEXT")
    private String mitigationPlan;

    /**
     * 责任人ID - 负责处理该风险的用户
     */
    @Column(name = "owner_id")
    private Long ownerId;

    /**
     * 状态 - 风险处理状态
     * OPEN: 未处理 - 新识别的风险
     * ASSESSING: 评估中 - 正在进行详细评估
     * MITIGATING: 处理中 - 正在实施应对措施
     * CLOSED: 已关闭 - 风险已处理完成
     * MONITORING: 监控中 - 需要持续监控
     */
    @NotBlank(message = "状态不能为空")
    @Column(name = "status", nullable = false, length = 20)
    private String status = "OPEN";

    /**
     * 识别日期 - 风险被识别的日期
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Column(name = "identified_date")
    private LocalDate identifiedDate;

    /**
     * 目标关闭日期 - 计划完成处理的日期
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Column(name = "target_close_date")
    private LocalDate targetCloseDate;

    /**
     * 实际关闭日期 - 实际完成处理的日期
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Column(name = "actual_close_date")
    private LocalDate actualCloseDate;

    /**
     * 逻辑删除标志 - 0: 正常, 1: 已删除
     */
    @TableLogic
    @Column(name = "deleted", nullable = false)
    private Integer deleted = 0;

    /**
     * 创建时间 - 风险首次记录时间
     */
    @TableField(fill = FieldFill.INSERT)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Column(name = "create_time", nullable = false, updatable = false)
    private LocalDateTime createTime;

    /**
     * 更新时间 - 最后更新时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Column(name = "update_time", nullable = false)
    private LocalDateTime updateTime;

    /**
     * 创建人 - 创建该风险记录的用户
     */
    @Column(name = "created_by", length = 50)
    private String createdBy;

    /**
     * 更新人 - 最后更新该风险的用户
     */
    @Column(name = "updated_by", length = 50)
    private String updatedBy;

    /**
     * 备注说明 - 风险相关备注
     */
    @Column(name = "remark", columnDefinition = "TEXT")
    private String remark;

    // ========== 业务方法 ==========

    /**
     * 计算风险评分
     * 评分 = 概率 × 影响程度
     */
    public void calculateRiskScore() {
        if (this.probability != null && this.impactDegree != null) {
            this.riskScore = new BigDecimal(probability * impactDegree);
        }
    }

    /**
     * 检查风险是否已关闭
     * @return true: 已关闭, false: 未关闭
     */
    public boolean isClosed() {
        return "CLOSED".equals(this.status);
    }

    /**
     * 检查风险是否严重
     * @return true: 严重风险, false: 非严重风险
     */
    public boolean isCritical() {
        return "CRITICAL".equals(this.riskLevel);
    }

    /**
     * 检查风险是否需要紧急处理
     * 条件: 严重风险 或 评分 >= 15
     * @return true: 需要紧急处理, false: 不需要
     */
    public boolean requiresUrgentAction() {
        if (isCritical()) {
            return true;
        }
        if (this.riskScore != null && this.riskScore.compareTo(new BigDecimal("15")) >= 0) {
            return true;
        }
        return false;
    }

    /**
     * 关闭风险
     */
    public void close() {
        this.status = "CLOSED";
        this.actualCloseDate = LocalDate.now();
    }

    /**
     * 开始处理风险
     */
    public void startMitigation() {
        this.status = "MITIGATING";
    }

    /**
     * 重新打开风险
     */
    public void reopen() {
        this.status = "OPEN";
        this.actualCloseDate = null;
    }
}