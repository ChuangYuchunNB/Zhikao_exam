package com.zhikao.service;

import com.zhikao.common.PageResult;
import com.zhikao.entity.User;

/**
 * 用户业务接口：登录、注册、个人资料、改密与后台用户管理。
 */
public interface UserService {

    User login(String username, String password);

    void register(User user);

    User getById(Integer id);

    void updateProfile(Integer userId, String realName, String college, String major, String phone, String email);

    void changePassword(Integer userId, String oldPassword, String newPassword, String confirmPassword);

    PageResult<User> findPage(String keyword, String role, Integer status, int pageNum, int pageSize);

    void addByAdmin(User user, String rawPassword);

    void updateByAdmin(User user);

    void toggleStatus(Integer id);

    void resetPassword(Integer id);
}
