package com.gamemarket.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.gamemarket.dto.*;
import com.gamemarket.entity.User;

/**
 * 用户服务接口
 */
public interface UserService extends IService<User> {

    /**
     * 用户注册
     */
    void register(RegisterDTO dto);

    /**
     * 用户登录
     */
    LoginVO login(LoginDTO dto);

    /**
     * 根据token获取用户信息
     */
    UserVO getUserInfo(Long userId);

    /**
     * 更新用户信息
     */
    void updateUserInfo(Long userId, UserVO userVO);

    /**
     * 充值余额
     */
    void recharge(Long userId, java.math.BigDecimal amount);

    /**
     * 修改密码
     */
    void changePassword(Long userId, String oldPassword, String newPassword);
}

