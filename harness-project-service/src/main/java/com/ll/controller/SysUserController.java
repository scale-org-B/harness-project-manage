package com.ll.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ll.entity.SysUser;
import com.ll.service.SysUserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 用户管理控制器
 *
 * 功能说明:
 * - 用户CRUD操作的REST API
 * - 用户认证和授权接口
 * - 用户管理功能接口
 * - 统一响应格式
 *
 * API路径: /api/users
 *
 * 作者: quanleilei
 * 创建日期: 2026-04-20
 */
@Slf4j
@RestController
@RequestMapping("/users")
public class SysUserController {

    private final SysUserService userService;

    public SysUserController(SysUserService userService) {
        this.userService = userService;
    }

    /**
     * 用户登录
     *
     * POST /api/users/login
     *
     * @param request 登录请求 {username, password}
     * @return 登录结果
     */
    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@RequestBody Map<String, String> request) {
        String username = request.get("username");
        String password = request.get("password");

        SysUser user = userService.validateLogin(username, password);

        Map<String, Object> response = new HashMap<>();
        if (user != null) {
            response.put("success", true);
            response.put("message", "登录成功");
            response.put("data", getUserInfo(user));

            log.info("用户登录成功: {}", username);
        } else {
            response.put("success", false);
            response.put("message", "用户名或密码错误");

            log.warn("用户登录失败: {}", username);
        }

        return ResponseEntity.ok(response);
    }

    /**
     * 创建用户
     *
     * POST /api/users
     *
     * @param user 用户对象
     * @return 创建结果
     */
    @PostMapping
    public ResponseEntity<Map<String, Object>> createUser(@Valid @RequestBody SysUser user) {
        Map<String, Object> response = new HashMap<>();

        try {
            SysUser createdUser = userService.createUser(user);
            response.put("success", true);
            response.put("message", "用户创建成功");
            response.put("data", getUserInfo(createdUser));

            log.info("创建用户成功: {}", user.getUsername());
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "创建用户失败: " + e.getMessage());

            log.error("创建用户失败: {}", e.getMessage());
        }

        return ResponseEntity.ok(response);
    }

    /**
     * 更新用户
     *
     * PUT /api/users/{id}
     *
     * @param id 用户ID
     * @param user 用户对象
     * @return 更新结果
     */
    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> updateUser(@PathVariable Long id, @Valid @RequestBody SysUser user) {
        Map<String, Object> response = new HashMap<>();

        try {
            user.setId(id);
            SysUser updatedUser = userService.updateUser(user);
            response.put("success", true);
            response.put("message", "用户更新成功");
            response.put("data", getUserInfo(updatedUser));

            log.info("更新用户成功: {}", user.getUsername());
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "更新用户失败: " + e.getMessage());

            log.error("更新用户失败: {}", e.getMessage());
        }

        return ResponseEntity.ok(response);
    }

    /**
     * 删除用户
     *
     * DELETE /api/users/{id}
     *
     * @param id 用户ID
     * @return 删除结果
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> deleteUser(@PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();

        try {
            userService.deleteUser(id);
            response.put("success", true);
            response.put("message", "用户删除成功");

            log.info("删除用户成功: userId={}", id);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "删除用户失败: " + e.getMessage());

            log.error("删除用户失败: {}", e.getMessage());
        }

        return ResponseEntity.ok(response);
    }

    /**
     * 获取用户信息
     *
     * GET /api/users/{id}
     *
     * @param id 用户ID
     * @return 用户信息
     */
    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getUserById(@PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();

        try {
            SysUser user = userService.getById(id);
            if (user != null) {
                response.put("success", true);
                response.put("data", getUserInfo(user));
            } else {
                response.put("success", false);
                response.put("message", "用户不存在");
            }
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "获取用户失败: " + e.getMessage());
        }

        return ResponseEntity.ok(response);
    }

    /**
     * 分页查询用户
     *
     * GET /api/users?page={page}&size={size}&role={role}&department={department}&status={status}&keyword={keyword}
     *
     * @param page 页码
     * @param size 每页大小
     * @param role 角色
     * @param department 部门
     * @param status 状态
     * @param keyword 关键词
     * @return 用户列表
     */
    @GetMapping
    public ResponseEntity<Map<String, Object>> searchUsers(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String role,
            @RequestParam(required = false) String department,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String keyword) {

        Map<String, Object> response = new HashMap<>();

        try {
            Page<SysUser> pageParam = new Page<>(page, size);
            IPage<SysUser> userPage = userService.searchUsers(pageParam, role, department, status, keyword);

            response.put("success", true);
            response.put("data", getUserListInfo(userPage.getRecords()));
            response.put("total", userPage.getTotal());
            response.put("page", userPage.getCurrent());
            response.put("size", userPage.getSize());
            response.put("pages", userPage.getPages());

            log.info("查询用户列表成功: page={}, size={}, total={}", page, size, userPage.getTotal());
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "查询用户失败: " + e.getMessage());

            log.error("查询用户失败: {}", e.getMessage());
        }

        return ResponseEntity.ok(response);
    }

    /**
     * 修改用户密码
     *
     * PUT /api/users/{id}/password
     *
     * @param id 用户ID
     * @param request 密码请求 {oldPassword, newPassword}
     * @return 修改结果
     */
    @PutMapping("/{id}/password")
    public ResponseEntity<Map<String, Object>> changePassword(@PathVariable Long id, @RequestBody Map<String, String> request) {
        String oldPassword = request.get("oldPassword");
        String newPassword = request.get("newPassword");

        Map<String, Object> response = new HashMap<>();

        try {
            boolean success = userService.changePassword(id, oldPassword, newPassword);
            response.put("success", success);
            response.put("message", success ? "密码修改成功" : "密码修改失败");

            log.info("修改密码成功: userId={}", id);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "修改密码失败: " + e.getMessage());

            log.error("修改密码失败: {}", e.getMessage());
        }

        return ResponseEntity.ok(response);
    }

    /**
     * 启用/禁用用户
     *
     * PUT /api/users/{id}/status
     *
     * @param id 用户ID
     * @param request 状态请求 {status}
     * @return 修改结果
     */
    @PutMapping("/{id}/status")
    public ResponseEntity<Map<String, Object>> updateUserStatus(@PathVariable Long id, @RequestBody Map<String, Integer> request) {
        Integer status = request.get("status");

        Map<String, Object> response = new HashMap<>();

        try {
            userService.updateUserStatus(id, status);
            response.put("success", true);
            response.put("message", status == 1 ? "用户已启用" : "用户已禁用");

            log.info("{}用户成功: userId={}", status == 1 ? "启用" : "禁用", id);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "更新用户状态失败: " + e.getMessage());

            log.error("更新用户状态失败: {}", e.getMessage());
        }

        return ResponseEntity.ok(response);
    }

    /**
     * 重置用户密码
     *
     * PUT /api/users/{id}/reset-password
     *
     * @param id 用户ID
     * @param request 密码请求 {newPassword}
     * @return 重置结果
     */
    @PutMapping("/{id}/reset-password")
    public ResponseEntity<Map<String, Object>> resetPassword(@PathVariable Long id, @RequestBody Map<String, String> request) {
        String newPassword = request.get("newPassword");

        Map<String, Object> response = new HashMap<>();

        try {
            userService.resetPassword(id, newPassword);
            response.put("success", true);
            response.put("message", "密码重置成功");

            log.info("重置密码成功: userId={}", id);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "重置密码失败: " + e.getMessage());

            log.error("重置密码失败: {}", e.getMessage());
        }

        return ResponseEntity.ok(response);
    }

    /**
     * 获取用户信息（不包含密码）
     *
     * @param user 用户对象
     * @return 用户信息Map
     */
    private Map<String, Object> getUserInfo(SysUser user) {
        Map<String, Object> userInfo = new HashMap<>();
        userInfo.put("id", user.getId());
        userInfo.put("username", user.getUsername());
        userInfo.put("realName", user.getRealName());
        userInfo.put("email", user.getEmail());
        userInfo.put("phone", user.getPhone());
        userInfo.put("role", user.getRole());
        userInfo.put("department", user.getDepartment());
        userInfo.put("status", user.getStatus());
        userInfo.put("createTime", user.getCreateTime());
        userInfo.put("updateTime", user.getUpdateTime());
        userInfo.put("remark", user.getRemark());
        return userInfo;
    }

    /**
     * 获取用户列表信息（不包含密码）
     *
     * @param users 用户列表
     * @return 用户信息列表
     */
    private List<Map<String, Object>> getUserListInfo(List<SysUser> users) {
        return users.stream()
            .map(this::getUserInfo)
            .collect(java.util.stream.Collectors.toList());
    }
}