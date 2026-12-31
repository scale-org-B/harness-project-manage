package com.ll.repository;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ll.entity.WorkflowPolicy;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 流程策略数据访问层接口
 *
 * 功能说明:
 * - 提供流程策略数据的 CRUD 操作
 * - 继承 MyBatis-Plus BaseMapper 获得基础方法
 * - 支持流程策略的多条件查询
 * - 提供流程状态管理相关查询
 *
 * 作者: quanleilei
 * 创建日期: 2026-04-20
 */
@Mapper
public interface WorkflowPolicyRepository extends BaseMapper<WorkflowPolicy> {

    /**
     * 根据策略编码查询策略
     *
     * @param policyCode 策略编码
     * @return 流程策略对象，如果不存在返回 null
     */
    default WorkflowPolicy findByPolicyCode(@Param("policyCode") String policyCode) {
        return selectOne(
            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<WorkflowPolicy>()
                .eq(WorkflowPolicy::getPolicyCode, policyCode)
                .eq(WorkflowPolicy::getDeleted, 0)
        );
    }

    /**
     * 检查策略编码是否存在
     *
     * @param policyCode 策略编码
     * @return true: 存在, false: 不存在
     */
    default boolean existsByPolicyCode(@Param("policyCode") String policyCode) {
        return selectCount(
            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<WorkflowPolicy>()
                .eq(WorkflowPolicy::getPolicyCode, policyCode)
                .eq(WorkflowPolicy::getDeleted, 0)
        ) > 0;
    }

    /**
     * 根据策略类型查询策略列表
     *
     * @param policyType 策略类型
     * @return 策略列表
     */
    default java.util.List<WorkflowPolicy> findByPolicyType(@Param("policyType") String policyType) {
        return selectList(
            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<WorkflowPolicy>()
                .eq(WorkflowPolicy::getPolicyType, policyType)
                .eq(WorkflowPolicy::getDeleted, 0)
                .orderByDesc(WorkflowPolicy::getPriority)
                .orderByDesc(WorkflowPolicy::getCreateTime)
        );
    }

    /**
     * 根据状态查询策略列表
     *
     * @param status 状态 (1: 已发布, 0: 草稿, -1: 停用)
     * @return 策略列表
     */
    default java.util.List<WorkflowPolicy> findByStatus(@Param("status") Integer status) {
        return selectList(
            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<WorkflowPolicy>()
                .eq(WorkflowPolicy::getStatus, status)
                .eq(WorkflowPolicy::getDeleted, 0)
                .orderByDesc(WorkflowPolicy::getPriority)
                .orderByDesc(WorkflowPolicy::getCreateTime)
        );
    }

    /**
     * 查询已发布且有效的策略列表
     *
     * @return 有效策略列表
     */
    default java.util.List<WorkflowPolicy> findActivePolicies() {
        return selectList(
            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<WorkflowPolicy>()
                .eq(WorkflowPolicy::getStatus, 1)
                .eq(WorkflowPolicy::getDeleted, 0)
                .orderByDesc(WorkflowPolicy::getPriority)
                .orderByDesc(WorkflowPolicy::getCreateTime)
        );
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
    default IPage<WorkflowPolicy> searchPolicies(Page<WorkflowPolicy> page,
                                                   @Param("policyType") String policyType,
                                                   @Param("status") Integer status,
                                                   @Param("keyword") String keyword) {
        com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<WorkflowPolicy> wrapper =
            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<WorkflowPolicy>()
                .eq(WorkflowPolicy::getDeleted, 0);

        if (policyType != null && !policyType.isEmpty()) {
            wrapper.eq(WorkflowPolicy::getPolicyType, policyType);
        }

        if (status != null) {
            wrapper.eq(WorkflowPolicy::getStatus, status);
        }

        if (keyword != null && !keyword.isEmpty()) {
            wrapper.and(w -> w.like(WorkflowPolicy::getPolicyName, keyword)
                            .or()
                            .like(WorkflowPolicy::getPolicyCode, keyword));
        }

        wrapper.orderByDesc(WorkflowPolicy::getPriority)
                .orderByDesc(WorkflowPolicy::getCreateTime);

        return selectPage(page, wrapper);
    }
}