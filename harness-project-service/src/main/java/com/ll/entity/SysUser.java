package com.ll.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.persistence.*;
import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 用户实体类
 *
 * 功能说明:
 * - 系统用户信息管理
 * - 支持用户认证和授权
 * - 提供用户基本信息和角色权限
 *
 * 作者: quanleilei
 * 创建日期: 2026-04-20
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Entity
@Table(name = "sys_user")
public class SysUser implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 用户ID - 主键，自增长
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    /**
     * 用户名 - 登录账号，唯一标识
     */
    @NotBlank(message = "用户名不能为空")
    @Column(name = "username", nullable = false, unique = true, length = 50)
    private String username;

    /**
     * 密码 - 加密存储，使用 BCrypt 算法
     */
    @NotBlank(message = "密码不能为空")
    @Column(name = "password", nullable = false)
    private String password;

    /**
     * 真实姓名 - 用户真实名称
     */
    @NotBlank(message = "真实姓名不能为空")
    @Column(name = "real_name", nullable = false, length = 50)
    private String realName;

    /**
     * 邮箱地址 - 用于通知和找回密码
     */
    @Email(message = "邮箱格式不正确")
    @Column(name = "email", length = 100)
    private String email;

    /**
     * 联系电话 - 手机号码
     */
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
    @Column(name = "phone", length = 20)
    private String phone;

    /**
     * 角色 - 用户在系统中的角色
     * ADMIN: 系统管理员，拥有所有权限
     * USER: 普通用户，基本操作权限
     * AUDITOR: 审计员，只能查看审计日志
     */
    @Column(name = "role", nullable = false, length = 20)
    private String role = "USER";

    /**
     * 所属部门 - 用户所在的组织部门
     */
    @Column(name = "department", length = 100)
    private String department;

    /**
     * 状态 - 用户账号状态
     * 1: 启用
     * 0: 禁用
     */
    @Column(name = "status", nullable = false)
    private Integer status = 1;

    /**
     * 逻辑删除标志 - 0: 正常, 1: 已删除
     */
    @TableLogic
    @Column(name = "deleted", nullable = false)
    private Integer deleted = 0;

    /**
     * 创建时间 - 账号创建时间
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
     * 创建人 - 创建该用户的管理员
     */
    @Column(name = "created_by", length = 50)
    private String createdBy;

    /**
     * 更新人 - 最后更新人
     */
    @Column(name = "updated_by", length = 50)
    private String updatedBy;

    /**
     * 备注说明 - 用户相关备注信息
     */
    @Column(name = "remark", columnDefinition = "TEXT")
    private String remark;

    // ========== 业务方法 ==========

    /**
     * 检查用户是否为管理员
     * @return true: 是管理员, false: 不是管理员
     */
    public boolean isAdmin() {
        return "ADMIN".equals(this.role);
    }

    /**
     * 检查用户是否启用
     * @return true: 启用, false: 禁用
     */
    public boolean isActive() {
        return this.status != null && this.status == 1;
    }

    /**
     * 检查用户是否为审计员
     * @return true: 是审计员, false: 不是审计员
     */
    public boolean isAuditor() {
        return "AUDITOR".equals(this.role);
    }
}