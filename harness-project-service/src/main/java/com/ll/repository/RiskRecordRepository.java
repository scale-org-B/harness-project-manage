package com.ll.repository;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ll.entity.RiskRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * 风险记录数据访问层接口
 *
 * 功能说明:
 * - 提供风险记录数据的 CRUD 操作
 * - 继承 MyBatis-Plus BaseMapper 获得基础方法
 * - 支持风险的等级分类和状态管理
 * - 提供风险分析和统计查询
 *
 * 作者: quanleilei
 * 创建日期: 2026-04-20
 */
@Mapper
public interface RiskRecordRepository extends BaseMapper<RiskRecord> {

    /**
     * 根据风险编号查询风险记录
     *
     * @param riskCode 风险编号
     * @return 风险记录对象，如果不存在返回 null
     */
    default RiskRecord findByRiskCode(@Param("riskCode") String riskCode) {
        return selectOne(
            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<RiskRecord>()
                .eq(RiskRecord::getRiskCode, riskCode)
                .eq(RiskRecord::getDeleted, 0)
        );
    }

    /**
     * 检查风险编号是否存在
     *
     * @param riskCode 风险编号
     * @return true: 存在, false: 不存在
     */
    default boolean existsByRiskCode(@Param("riskCode") String riskCode) {
        return selectCount(
            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<RiskRecord>()
                .eq(RiskRecord::getRiskCode, riskCode)
                .eq(RiskRecord::getDeleted, 0)
        ) > 0;
    }

    /**
     * 根据风险等级查询风险列表
     *
     * @param riskLevel 风险等级
     * @return 风险列表
     */
    default List<RiskRecord> findByRiskLevel(@Param("riskLevel") String riskLevel) {
        return selectList(
            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<RiskRecord>()
                .eq(RiskRecord::getRiskLevel, riskLevel)
                .eq(RiskRecord::getDeleted, 0)
                .orderByDesc(RiskRecord::getRiskScore)
                .orderByDesc(RiskRecord::getCreateTime)
        );
    }

    /**
     * 根据状态查询风险列表
     *
     * @param status 状态
     * @return 风险列表
     */
    default List<RiskRecord> findByStatus(@Param("status") String status) {
        return selectList(
            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<RiskRecord>()
                .eq(RiskRecord::getStatus, status)
                .eq(RiskRecord::getDeleted, 0)
                .orderByDesc(RiskRecord::getRiskScore)
                .orderByDesc(RiskRecord::getCreateTime)
        );
    }

    /**
     * 根据责任人查询风险列表
     *
     * @param ownerId 责任人ID
     * @return 风险列表
     */
    default List<RiskRecord> findByOwnerId(@Param("ownerId") Long ownerId) {
        return selectList(
            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<RiskRecord>()
                .eq(RiskRecord::getOwnerId, ownerId)
                .eq(RiskRecord::getDeleted, 0)
                .orderByDesc(RiskRecord::getRiskScore)
                .orderByDesc(RiskRecord::getCreateTime)
        );
    }

    /**
     * 查询需要紧急处理的风险
     * 严重风险或评分 >= 15 的风险
     *
     * @return 需要紧急处理的风险列表
     */
    default List<RiskRecord> findUrgentRisks() {
        return selectList(
            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<RiskRecord>()
                .and(w -> w.eq(RiskRecord::getRiskLevel, "CRITICAL")
                           .or()
                           .ge(RiskRecord::getRiskScore, new BigDecimal("15")))
                .ne(RiskRecord::getStatus, "CLOSED")
                .eq(RiskRecord::getDeleted, 0)
                .orderByDesc(RiskRecord::getRiskScore)
                .orderByDesc(RiskRecord::getCreateTime)
        );
    }

    /**
     * 查询超期未关闭的风险
     *
     * @param currentDate 当前日期
     * @return 超期风险列表
     */
    default List<RiskRecord> findOverdueRisks(@Param("currentDate") LocalDate currentDate) {
        return selectList(
            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<RiskRecord>()
                .lt(RiskRecord::getTargetCloseDate, currentDate)
                .ne(RiskRecord::getStatus, "CLOSED")
                .eq(RiskRecord::getDeleted, 0)
                .orderByAsc(RiskRecord::getTargetCloseDate)
        );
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
    default IPage<RiskRecord> searchRisks(Page<RiskRecord> page,
                                          @Param("riskLevel") String riskLevel,
                                          @Param("status") String status,
                                          @Param("ownerId") Long ownerId,
                                          @Param("keyword") String keyword) {
        com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<RiskRecord> wrapper =
            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<RiskRecord>()
                .eq(RiskRecord::getDeleted, 0);

        if (riskLevel != null && !riskLevel.isEmpty()) {
            wrapper.eq(RiskRecord::getRiskLevel, riskLevel);
        }

        if (status != null && !status.isEmpty()) {
            wrapper.eq(RiskRecord::getStatus, status);
        }

        if (ownerId != null) {
            wrapper.eq(RiskRecord::getOwnerId, ownerId);
        }

        if (keyword != null && !keyword.isEmpty()) {
            wrapper.and(w -> w.like(RiskRecord::getRiskName, keyword)
                            .or()
                            .like(RiskRecord::getRiskCode, keyword)
                            .or()
                            .like(RiskRecord::getRiskDescription, keyword));
        }

        wrapper.orderByDesc(RiskRecord::getRiskScore)
               .orderByDesc(RiskRecord::getCreateTime);

        return selectPage(page, wrapper);
    }
}