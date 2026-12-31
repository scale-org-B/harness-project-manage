package com.ll.repository;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ll.entity.SysUser;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 用户数据访问层接口
 *
 * 功能说明:
 * - 提供用户数据的 CRUD 操作
 * - 继承 MyBatis-Plus BaseMapper 获得基础方法
 * - 支持自定义查询方法
 * - 用户认证和授权数据访问
 *
 * 继承方法:
 * - insert: 插入用户
 * - deleteById: 删除用户
 * - updateById: 更新用户
 * - selectById: 根据ID查询用户
 * - selectList: 查询用户列表
 * - selectPage: 分页查询用户
 * - selectOne: 根据条件查询单个用户
 *
 * 作者: quanleilei
 * 创建日期: 2026-04-20
 */
@Mapper
public interface SysUserRepository extends BaseMapper<SysUser> {

    /**
     * 根据用户名查询用户
     *
     * @param username 用户名
     * @return 用户对象，如果不存在返回 null
     */
    default SysUser findByUsername(@Param("username") String username) {
        return selectOne(
            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getUsername, username)
        );
    }

    /**
     * 根据邮箱查询用户
     *
     * @param email 邮箱地址
     * @return 用户对象，如果不存在返回 null
     */
    default SysUser findByEmail(@Param("email") String email) {
        return selectOne(
            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getEmail, email)
        );
    }

    /**
     * 检查用户名是否存在
     *
     * @param username 用户名
     * @return true: 存在, false: 不存在
     */
    default boolean existsByUsername(@Param("username") String username) {
        return selectCount(
            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getUsername, username)
        ) > 0;
    }

    /**
     * 检查邮箱是否存在
     *
     * @param email 邮箱地址
     * @return true: 存在, false: 不存在
     */
    default boolean existsByEmail(@Param("email") String email) {
        return selectCount(
            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getEmail, email)
        ) > 0;
    }

    /**
     * 根据角色查询用户列表
     *
     * @param role 角色
     * @return 用户列表
     */
    default java.util.List<SysUser> findByRole(@Param("role") String role) {
        return selectList(
            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getRole, role)
                .eq(SysUser::getDeleted, 0)
        );
    }

    /**
     * 根据部门查询用户列表
     *
     * @param department 部门名称
     * @return 用户列表
     */
    default java.util.List<SysUser> findByDepartment(@Param("department") String department) {
        return selectList(
            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getDepartment, department)
                .eq(SysUser::getDeleted, 0)
        );
    }
}