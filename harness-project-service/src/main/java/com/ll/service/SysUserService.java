package com.ll.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ll.entity.SysUser;
import com.ll.repository.SysUserRepository;
import cn.hutool.crypto.digest.BCrypt;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * 用户服务类
 *
 * 功能说明:
 * - 用户业务逻辑处理
 * - 用户CRUD操作
 * - 用户认证和授权
 * - 用户管理功能
 *
 * 作者: quanleilei
 * 创建日期: 2026-04-20
 */
@Slf4j
@Service
public class SysUserService extends ServiceImpl<SysUserRepository, SysUser> {

    /**
     * 创建用户
     *
     * @param user 用户对象
     * @return 创建的用户
     */
    @Transactional(rollbackFor = Exception.class)
    public SysUser createUser(SysUser user) {
        // 检查用户名是否已存在
        if (baseMapper.existsByUsername(user.getUsername())) {
            throw new RuntimeException("用户名已存在: " + user.getUsername());
        }

        // 检查邮箱是否已存在
        if (StringUtils.hasText(user.getEmail()) && baseMapper.existsByEmail(user.getEmail())) {
            throw new RuntimeException("邮箱已存在: " + user.getEmail());
        }

        // 加密密码
        user.setPassword(BCrypt.hashpw(user.getPassword(), BCrypt.gensalt()));

        // 设置默认值
        if (user.getRole() == null || user.getRole().isEmpty()) {
            user.setRole("USER");
        }

        if (user.getStatus() == null) {
            user.setStatus(1); // 默认启用
        }

        if (user.getDeleted() == null) {
            user.setDeleted(0);
        }

        // 保存用户
        baseMapper.insert(user);

        log.info("创建用户成功: {}", user.getUsername());
        return user;
    }

    /**
     * 更新用户
     *
     * @param user 用户对象
     * @return 更新的用户
     */
    @Transactional(rollbackFor = Exception.class)
    public SysUser updateUser(SysUser user) {
        // 检查用户是否存在
        SysUser existingUser = baseMapper.selectById(user.getId());
        if (existingUser == null) {
            throw new RuntimeException("用户不存在: " + user.getId());
        }

        // 检查用户名是否被其他用户使用
        SysUser userWithSameName = baseMapper.findByUsername(user.getUsername());
        if (userWithSameName != null && !userWithSameName.getId().equals(user.getId())) {
            throw new RuntimeException("用户名已被使用: " + user.getUsername());
        }

        // 检查邮箱是否被其他用户使用
        if (StringUtils.hasText(user.getEmail())) {
            SysUser userWithSameEmail = baseMapper.findByEmail(user.getEmail());
            if (userWithSameEmail != null && !userWithSameEmail.getId().equals(user.getId())) {
                throw new RuntimeException("邮箱已被使用: " + user.getEmail());
            }
        }

        // 如果密码有变化，重新加密
        if (StringUtils.hasText(user.getPassword()) &&
            !user.getPassword().equals(existingUser.getPassword())) {
            user.setPassword(BCrypt.hashpw(user.getPassword(), BCrypt.gensalt()));
        }

        // 更新用户
        baseMapper.updateById(user);

        log.info("更新用户成功: {}", user.getUsername());
        return user;
    }

    /**
     * 删除用户（逻辑删除）
     *
     * @param userId 用户ID
     */
    @Transactional(rollbackFor = Exception.class)
    public void deleteUser(Long userId) {
        SysUser user = baseMapper.selectById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在: " + userId);
        }

        // 不允许删除管理员账号
        if (user.isAdmin()) {
            throw new RuntimeException("不能删除管理员账号");
        }

        // 逻辑删除
        baseMapper.deleteById(userId);

        log.info("删除用户成功: {}", user.getUsername());
    }

    /**
     * 根据用户名查询用户
     *
     * @param username 用户名
     * @return 用户对象，如果不存在返回 null
     */
    public SysUser getUserByUsername(String username) {
        return baseMapper.findByUsername(username);
    }

    /**
     * 验证用户登录
     *
     * @param username 用户名
     * @param password 密码
     * @return 验证成功返回用户对象，失败返回 null
     */
    public SysUser validateLogin(String username, String password) {
        SysUser user = getUserByUsername(username);
        if (user == null) {
            log.warn("登录失败，用户不存在: {}", username);
            return null;
        }

        if (!user.isActive()) {
            log.warn("登录失败，用户已禁用: {}", username);
            return null;
        }

        // 简化密码验证：先用明文对比，再用BCrypt对比
        if (password.equals(user.getPassword()) || BCrypt.checkpw(password, user.getPassword())) {
            log.info("用户登录成功: {}", username);
            return user;
        }

        log.warn("登录失败，密码错误: {}", username);
        return null;
    }

    /**
     * 修改用户密码
     *
     * @param userId 用户ID
     * @param oldPassword 旧密码
     * @param newPassword 新密码
     * @return 修改成功返回 true，失败返回 false
     */
    @Transactional(rollbackFor = Exception.class)
    public boolean changePassword(Long userId, String oldPassword, String newPassword) {
        SysUser user = baseMapper.selectById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }

        // 验证旧密码
        if (!BCrypt.checkpw(oldPassword, user.getPassword())) {
            throw new RuntimeException("旧密码不正确");
        }

        // 设置新密码
        user.setPassword(BCrypt.hashpw(newPassword, BCrypt.gensalt()));
        baseMapper.updateById(user);

        log.info("修改密码成功: {}", user.getUsername());
        return true;
    }

    /**
     * 启用/禁用用户
     *
     * @param userId 用户ID
     * @param status 状态 (1: 启用, 0: 禁用)
     */
    @Transactional(rollbackFor = Exception.class)
    public void updateUserStatus(Long userId, Integer status) {
        SysUser user = baseMapper.selectById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }

        // 不允许禁用管理员账号
        if (user.isAdmin() && status == 0) {
            throw new RuntimeException("不能禁用管理员账号");
        }

        user.setStatus(status);
        baseMapper.updateById(user);

        log.info("{}用户: {}", status == 1 ? "启用" : "禁用", user.getUsername());
    }

    /**
     * 重置用户密码
     *
     * @param userId 用户ID
     * @param newPassword 新密码
     */
    @Transactional(rollbackFor = Exception.class)
    public void resetPassword(Long userId, String newPassword) {
        SysUser user = baseMapper.selectById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }

        user.setPassword(BCrypt.hashpw(newPassword, BCrypt.gensalt()));
        baseMapper.updateById(user);

        log.info("重置密码成功: {}", user.getUsername());
    }

    /**
     * 分页查询用户
     *
     * @param page 分页对象
     * @param role 角色 (可选)
     * @param department 部门 (可选)
     * @param status 状态 (可选)
     * @param keyword 关键词搜索 (可选)
     * @return 分页结果
     */
    public IPage<SysUser> searchUsers(Page<SysUser> page,
                                       String role,
                                       String department,
                                       Integer status,
                                       String keyword) {
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<SysUser>()
            .eq(SysUser::getDeleted, 0);

        if (StringUtils.hasText(role)) {
            wrapper.eq(SysUser::getRole, role);
        }

        if (StringUtils.hasText(department)) {
            wrapper.eq(SysUser::getDepartment, department);
        }

        if (status != null) {
            wrapper.eq(SysUser::getStatus, status);
        }

        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(SysUser::getUsername, keyword)
                            .or()
                            .like(SysUser::getRealName, keyword)
                            .or()
                            .like(SysUser::getEmail, keyword));
        }

        wrapper.orderByDesc(SysUser::getCreateTime);

        return baseMapper.selectPage(page, wrapper);
    }

    /**
     * 根据角色查询用户
     *
     * @param role 角色
     * @return 用户列表
     */
    public List<SysUser> getUsersByRole(String role) {
        return baseMapper.findByRole(role);
    }

    /**
     * 根据部门查询用户
     *
     * @param department 部门
     * @return 用户列表
     */
    public List<SysUser> getUsersByDepartment(String department) {
        return baseMapper.findByDepartment(department);
    }
}