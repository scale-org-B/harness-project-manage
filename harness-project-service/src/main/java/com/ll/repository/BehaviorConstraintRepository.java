package com.ll.repository;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ll.entity.BehaviorConstraint;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 行为约束数据访问层接口
 *
 * 功能说明:
 * - 提供行为约束数据的 CRUD 操作
 * - 继承 MyBatis-Plus BaseMapper 获得基础方法
 * - 支持约束规则的多条件查询
 * - 提供违规统计和监控相关查询
 *
 * 作者: quanleilei
 * 创建日期: 2026-04-20
 */
@Mapper
public interface BehaviorConstraintRepository extends BaseMapper<BehaviorConstraint> {

    /**
     * 根据约束编码查询约束
     *
     * @param constraintCode 约束编码
     * @return 约束对象，如果不存在返回 null
     */
    default BehaviorConstraint findByConstraintCode(@Param("constraintCode") String constraintCode) {
        return selectOne(
            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<BehaviorConstraint>()
                .eq(BehaviorConstraint::getConstraintCode, constraintCode)
                .eq(BehaviorConstraint::getDeleted, 0)
        );
    }

    /**
     * 检查约束编码是否存在
     *
     * @param constraintCode 约束编码
     * @return true: 存在, false: 不存在
     */
    default boolean existsByConstraintCode(@Param("constraintCode") String constraintCode) {
        return selectCount(
            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<BehaviorConstraint>()
                .eq(BehaviorConstraint::getConstraintCode, constraintCode)
                .eq(BehaviorConstraint::getDeleted, 0)
        ) > 0;
    }

    /**
     * 根据约束类型查询约束列表
     *
     * @param constraintType 约束类型
     * @return 约束列表
     */
    default List<BehaviorConstraint> findByConstraintType(@Param("constraintType") String constraintType) {
        return selectList(
            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<BehaviorConstraint>()
                .eq(BehaviorConstraint::getConstraintType, constraintType)
                .eq(BehaviorConstraint::getDeleted, 0)
                .orderByDesc(BehaviorConstraint::getCreateTime)
        );
    }

    /**
     * 查询启用的约束列表
     *
     * @return 启用的约束列表
     */
    default List<BehaviorConstraint> findEnabledConstraints() {
        return selectList(
            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<BehaviorConstraint>()
                .eq(BehaviorConstraint::getStatus, 1)
                .eq(BehaviorConstraint::getDeleted, 0)
                .orderByDesc(BehaviorConstraint::getCreateTime)
        );
    }

    /**
     * 根据目标模块查询约束列表
     *
     * @param targetModule 目标模块
     * @return 约束列表
     */
    default List<BehaviorConstraint> findByTargetModule(@Param("targetModule") String targetModule) {
        return selectList(
            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<BehaviorConstraint>()
                .and(w -> w.eq(BehaviorConstraint::getTargetModule, targetModule)
                           .or()
                           .eq(BehaviorConstraint::getTargetModule, "ALL"))
                .eq(BehaviorConstraint::getStatus, 1)
                .eq(BehaviorConstraint::getDeleted, 0)
                .orderByDesc(BehaviorConstraint::getCreateTime)
        );
    }

    /**
     * 查询需要告警的约束
     * 违规次数 >= 告警阈值的约束
     *
     * @return 需要告警的约束列表
     */
    default List<BehaviorConstraint> findAlertConstraints() {
        return selectList(
            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<BehaviorConstraint>()
                .isNotNull(BehaviorConstraint::getAlertThreshold)
                .apply("violation_count >= alert_threshold")
                .eq(BehaviorConstraint::getStatus, 1)
                .eq(BehaviorConstraint::getDeleted, 0)
                .orderByDesc(BehaviorConstraint::getViolationCount)
        );
    }

    /**
     * 查询违规次数最多的约束
     *
     * @param limit 限制数量
     * @return 违规次数最多的约束列表
     */
    default List<BehaviorConstraint> findTopViolations(@Param("limit") int limit) {
        return selectList(
            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<BehaviorConstraint>()
                .eq(BehaviorConstraint::getStatus, 1)
                .eq(BehaviorConstraint::getDeleted, 0)
                .gt(BehaviorConstraint::getViolationCount, 0)
                .orderByDesc(BehaviorConstraint::getViolationCount)
                .last("LIMIT " + limit)
        );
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
    default IPage<BehaviorConstraint> searchConstraints(Page<BehaviorConstraint> page,
                                                         @Param("constraintType") String constraintType,
                                                         @Param("status") Integer status,
                                                         @Param("targetModule") String targetModule,
                                                         @Param("keyword") String keyword) {
        com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<BehaviorConstraint> wrapper =
            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<BehaviorConstraint>()
                .eq(BehaviorConstraint::getDeleted, 0);

        if (constraintType != null && !constraintType.isEmpty()) {
            wrapper.eq(BehaviorConstraint::getConstraintType, constraintType);
        }

        if (status != null) {
            wrapper.eq(BehaviorConstraint::getStatus, status);
        }

        if (targetModule != null && !targetModule.isEmpty()) {
            wrapper.eq(BehaviorConstraint::getTargetModule, targetModule);
        }

        if (keyword != null && !keyword.isEmpty()) {
            wrapper.and(w -> w.like(BehaviorConstraint::getConstraintName, keyword)
                            .or()
                            .like(BehaviorConstraint::getConstraintCode, keyword));
        }

        wrapper.orderByDesc(BehaviorConstraint::getCreateTime);

        return selectPage(page, wrapper);
    }
}