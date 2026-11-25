package com.museum.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.museum.common.PageResult;
import com.museum.common.Result;
import com.museum.entity.Role;
import com.museum.entity.User;
import com.museum.mapper.RoleMapper;
import com.museum.service.UserService;
import com.museum.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/user")
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private RoleMapper roleMapper;

    @GetMapping("/info")
    public Result<User> getUserInfo(HttpServletRequest request) {
        try {
            String token = request.getHeader("Authorization").substring(7);
            Long userId = jwtUtil.getUserIdFromToken(token);
            User user = userService.getUserInfo(userId);
            return Result.success(user);
        } catch (Exception e) {
            return Result.error("获取用户信息失败：" + e.getMessage());
        }
    }

    @PutMapping("/info")
    public Result<Void> updateUserInfo(@RequestBody User user, HttpServletRequest request) {
        try {
            String token = request.getHeader("Authorization").substring(7);
            Long userId = jwtUtil.getUserIdFromToken(token);
            userService.updateUserInfo(userId, user);
            return Result.success("更新成功");
        } catch (Exception e) {
            return Result.error("更新失败：" + e.getMessage());
        }
    }

    @PutMapping("/password")
    public Result<Void> updatePassword(@RequestBody Map<String, String> requestBody, HttpServletRequest request) {
        try {
            String token = request.getHeader("Authorization").substring(7);
            Long userId = jwtUtil.getUserIdFromToken(token);
            String oldPassword = requestBody.get("oldPassword");
            String newPassword = requestBody.get("newPassword");
            userService.updatePassword(userId, oldPassword, newPassword);
            return Result.success("密码修改成功");
        } catch (Exception e) {
            return Result.error("密码修改失败：" + e.getMessage());
        }
    }

    @GetMapping("/list")
    public Result<PageResult<User>> getUserList(
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size,
            @RequestParam(required = false) String keyword) {
        Page<User> page = new Page<>(current, size);
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        if (keyword != null && !keyword.trim().isEmpty()) {
            wrapper.like(User::getUsername, keyword)
                    .or().like(User::getRealName, keyword)
                    .or().like(User::getPhone, keyword)
                    .or().like(User::getEmail, keyword);
        }
        Page<User> result = userService.page(page, wrapper);
        
        // 为每个用户添加roleCode
        List<User> usersWithRole = result.getRecords().stream().map(user -> {
            Role role = roleMapper.selectById(user.getRoleId());
            if (role != null) {
                user.setRoleCode(role.getRoleCode());
            }
            return user;
        }).collect(Collectors.toList());
        
        PageResult<User> pageResult = new PageResult<>(result.getTotal(), usersWithRole);
        return Result.success(pageResult);
    }

    @PostMapping
    public Result<Void> addUser(@RequestBody User user) {
        userService.save(user);
        return Result.success("添加成功");
    }

    @PutMapping("/{id}")
    public Result<Void> updateUser(@PathVariable Long id, @RequestBody User user) {
        // 检查是否为超级管理员
        User existingUser = userService.getById(id);
        if (existingUser == null) {
            return Result.error("用户不存在");
        }
        
        // 检查是否为超级管理员（roleCode为ROLE_ADMIN或用户名为admin）
        Role role = roleMapper.selectById(existingUser.getRoleId());
        boolean isSuperAdmin = (role != null && "ROLE_ADMIN".equals(role.getRoleCode())) || "admin".equals(existingUser.getUsername());
        if (isSuperAdmin) {
            return Result.error("超级管理员不允许被编辑");
        }
        
        user.setId(id);
        userService.updateById(user);
        return Result.success("更新成功");
    }

    @DeleteMapping("/{id}")
    public Result<Void> deleteUser(@PathVariable Long id) {
        // 检查是否为超级管理员
        User user = userService.getById(id);
        if (user == null) {
            return Result.error("用户不存在");
        }
        
        // 检查是否为超级管理员（roleCode为ROLE_ADMIN或用户名为admin）
        Role role = roleMapper.selectById(user.getRoleId());
        boolean isSuperAdmin = (role != null && "ROLE_ADMIN".equals(role.getRoleCode())) || "admin".equals(user.getUsername());
        if (isSuperAdmin) {
            return Result.error("超级管理员不允许被删除");
        }
        
        userService.removeById(id);
        return Result.success("删除成功");
    }

    @PutMapping("/{id}/reset-password")
    public Result<Void> resetPassword(@PathVariable Long id, @RequestBody Map<String, String> requestBody) {
        try {
            // 检查是否为超级管理员
            User user = userService.getById(id);
            if (user == null) {
                return Result.error("用户不存在");
            }
            
            // 检查是否为超级管理员（roleCode为ROLE_ADMIN或用户名为admin）
            Role role = roleMapper.selectById(user.getRoleId());
            boolean isSuperAdmin = (role != null && "ROLE_ADMIN".equals(role.getRoleCode())) || "admin".equals(user.getUsername());
            if (isSuperAdmin) {
                return Result.error("超级管理员密码不允许被重置");
            }
            
            String newPassword = requestBody.get("newPassword");
            if (newPassword == null || newPassword.length() < 6) {
                return Result.error("新密码长度不能少于6位");
            }
            userService.resetPassword(id, newPassword);
            return Result.success("密码重置成功");
        } catch (Exception e) {
            return Result.error("密码重置失败：" + e.getMessage());
        }
    }

    @GetMapping("/roles")
    public Result<List<Role>> getRoleList() {
        List<Role> roles = roleMapper.selectList(null);
        return Result.success(roles);
    }
}

