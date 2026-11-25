package com.museum.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.museum.dto.LoginDTO;
import com.museum.dto.RegisterDTO;
import com.museum.entity.User;

public interface UserService extends IService<User> {
    User register(RegisterDTO registerDTO);
    String login(LoginDTO loginDTO);
    User getUserInfo(Long userId);
    void updatePassword(Long userId, String oldPassword, String newPassword);
    void updateUserInfo(Long userId, User user);
    void resetPassword(Long userId, String newPassword);
}

