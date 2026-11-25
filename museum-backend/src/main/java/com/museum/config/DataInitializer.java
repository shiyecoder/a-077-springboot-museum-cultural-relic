package com.museum.config;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.museum.entity.*;
import com.museum.mapper.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private RoleMapper roleMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private CategoryMapper categoryMapper;

    @Autowired
    private ArtifactMapper artifactMapper;

    @Autowired
    private AppointmentMapper appointmentMapper;

    @Autowired
    private MaintenanceMapper maintenanceMapper;

    @Autowired
    private ConsultationMapper consultationMapper;

    @Override
    public void run(String... args) throws Exception {
        // 初始化角色
        initRoles();
        // 初始化管理员账号
        initAdminUser();
        // 初始化测试数据
    }

    private void initRoles() {
        // 检查普通用户角色
        LambdaQueryWrapper<Role> userRoleWrapper = new LambdaQueryWrapper<>();
        userRoleWrapper.eq(Role::getRoleCode, "ROLE_USER");
        Role userRole = roleMapper.selectOne(userRoleWrapper);
        if (userRole == null) {
            Role role = new Role();
            role.setRoleName("普通用户");
            role.setRoleCode("ROLE_USER");
            role.setDescription("普通注册用户");
            role.setCreateTime(LocalDateTime.now());
            roleMapper.insert(role);
        }

        // 检查管理员角色
        LambdaQueryWrapper<Role> adminRoleWrapper = new LambdaQueryWrapper<>();
        adminRoleWrapper.eq(Role::getRoleCode, "ROLE_ADMIN");
        Role adminRole = roleMapper.selectOne(adminRoleWrapper);
        if (adminRole == null) {
            Role role = new Role();
            role.setRoleName("管理员");
            role.setRoleCode("ROLE_ADMIN");
            role.setDescription("系统管理员");
            role.setCreateTime(LocalDateTime.now());
            roleMapper.insert(role);
        }
    }

    private void initAdminUser() {
        // 检查管理员账号是否存在
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, "admin");
        User adminUser = userMapper.selectOne(wrapper);

        if (adminUser == null) {
            // 获取管理员角色
            LambdaQueryWrapper<Role> roleWrapper = new LambdaQueryWrapper<>();
            roleWrapper.eq(Role::getRoleCode, "ROLE_ADMIN");
            Role adminRole = roleMapper.selectOne(roleWrapper);

            if (adminRole != null) {
                // 创建管理员账号
                User user = new User();
                user.setUsername("admin");
                user.setPassword(passwordEncoder.encode("admin123")); // 使用BCrypt加密
                user.setRealName("系统管理员");
                user.setRoleId(adminRole.getId());
                user.setStatus(1); // 启用
                user.setCreateTime(LocalDateTime.now());
                userMapper.insert(user);
                System.out.println("默认管理员账号创建成功：admin/admin123");
            }
        } else {
            // 如果管理员账号已存在，更新密码为 admin123（确保密码正确）
            String encodedPassword = passwordEncoder.encode("admin123");
            adminUser.setPassword(encodedPassword);
            userMapper.updateById(adminUser);
            System.out.println("管理员账号密码已重置为：admin123");
        }
    }
}








