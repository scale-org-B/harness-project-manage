package com.ll.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.persistence.*;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Map;

/**
 * 流程策略实体类
 *
 * 功能说明:
 * - 定义和管理业务流程规范
 * - 配置流程审批、评审、检查规则
 * - 支持流程版本控制和状态管理
 * - 实现流程的发布和监控
 *
 * 作者: quanleilei
 * 创建日期: 2026-04-20
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Entity
@Table(name = "workflow_policy")
public class WorkflowPolicy implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 策略ID - 主键，自增长
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    /**
     * 策略名称 - 流程策略的显示名称
     */
    @NotBlank(message = "策略名称不能为空")
    @Column(name = "policy_name", nullable = false, length = 100)
    private String policyName;

    /**
     * 策略编码 - 唯一标识，用于系统内部引用
     */
    @NotBlank(message = "策略编码不能为空")
    @Column(name = "policy_code", nullable = false, unique = true, length = 50)
    private String policyCode;

    /**
     * 策略类型 - 流程策略的分类
     * APPROVAL: 审批流程 - 需要多人按步骤审批
     * REVIEW: 评审流程 - 需要专家评审
     * CHECK: 检查流程 - 自动化或人工检查
     */
    @NotBlank(message = "策略类型不能为空")
    @Column(name = "policy_type", nullable = false, length = 50)
    private String policyType;

    /**
     * 策略内容 - JSON格式的详细配置
     * 存储流程步骤、审批人、条件等详细信息
     * 使用 JacksonTypeHandler 处理 JSON 序列化
     * 示例: {"steps":[{"name":"部门审批","approvers":["manager"]}]}
     */
    @NotBlank(message = "策略内容不能为空")
    @TableField(typeHandler = JacksonTypeHandler.class)
    @Column(name = "policy_content", nullable = false, columnDefinition = "TEXT")
    private String policyContent;

    /**
     * 版本号 - 策略的版本标识
     * 格式: 主版本.次版本，如 1.0, 1.1, 2.0
     */
    @Column(name = "version", nullable = false, length = 20)
    private String version = "1.0";

    /**
     * 状态 - 策略的发布状态
     * 1: 已发布 - 正式生效使用
     * 0: 草稿 - 编辑中，未发布
     * -1: 停用 - 已停止使用
     */
    @Column(name = "status", nullable = false)
    private Integer status = 0;

    /**
     * 优先级 - 数值越大优先级越高
     * 用于多个策略匹配时的优先级排序
     */
    @Column(name = "priority", nullable = false)
    private Integer priority = 0;

    /**
     * 生效时间 - 策略开始生效的时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Column(name = "effective_time")
    private LocalDateTime effectiveTime;

    /**
     * 失效时间 - 策略停止生效的时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Column(name = "expiry_time")
    private LocalDateTime expiryTime;

    /**
     * 创建人ID - 创建该策略的用户
     */
    @Column(name = "creator_id")
    private Long creatorId;

    /**
     * 更新人ID - 最后更新该策略的用户
     */
    @Column(name = "updater_id")
    private Long updaterId;

    /**
     * 逻辑删除标志 - 0: 正常, 1: 已删除
     */
    @TableLogic
    @Column(name = "deleted", nullable = false)
    private Integer deleted = 0;

    /**
     * 创建时间 - 记录创建时间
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
     * 备注说明 - 策略相关的备注信息
     */
    @Column(name = "remark", columnDefinition = "TEXT")
    private String remark;

    // ========== 业务方法 ==========

    /**
     * 检查策略是否已发布
     * @return true: 已发布, false: 未发布
     */
    public boolean isPublished() {
        return this.status != null && this.status == 1;
    }

    /**
     * 检查策略是否为草稿状态
     * @return true: 草稿, false: 非草稿
     */
    public boolean isDraft() {
        return this.status != null && this.status == 0;
    }

    /**
     * 检查策略是否停用
     * @return true: 已停用, false: 未停用
     */
    public boolean isDisabled() {
        return this.status != null && this.status == -1;
    }

    /**
     * 检查策略是否在有效期内
     * @return true: 有效, false: 无效
     */
    public boolean isValid() {
        LocalDateTime now = LocalDateTime.now();
        boolean afterEffective = effectiveTime == null || now.isAfter(effectiveTime);
        boolean beforeExpiry = expiryTime == null || now.isBefore(expiryTime);
        return afterEffective && beforeExpiry && isPublished();
    }

    /**
     * 发布策略
     */
    public void publish() {
        this.status = 1;
        if (this.effectiveTime == null) {
            this.effectiveTime = LocalDateTime.now();
        }
    }

    /**
     * 停用策略
     */
    public void disable() {
        this.status = -1;
    }

    /**
     * 将策略内容解析为Map
     * @return 策略内容Map，如果解析失败返回null
     */
    public Map<String, Object> getContentAsMap() {
        try {
            com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();
            return mapper.readValue(this.policyContent, Map.class);
        } catch (Exception e) {
            return null;
        }
    }
}