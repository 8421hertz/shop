package com.gamemarket.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.crypto.digest.BCrypt;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.gamemarket.common.BusinessException;
import com.gamemarket.dto.*;
import com.gamemarket.entity.User;
import com.gamemarket.mapper.UserMapper;
import com.gamemarket.service.UserService;
import com.gamemarket.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

/**
 * 用户服务实现类
 */
@Service
@RequiredArgsConstructor
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    private final JwtUtil jwtUtil;

    @Override
    @Transactional
    public void register(RegisterDTO dto) {
        // 验证两次密码是否一致
        if (!dto.getPassword().equals(dto.getConfirmPassword())) {
            throw BusinessException.of("两次密码不一致");
        }

        // 检查用户名是否已存在
        Long count = this.lambdaQuery()
                .eq(User::getUsername, dto.getUsername())
                .count();
        if (count > 0) {
            throw BusinessException.of("用户名已存在");
        }

        // 检查邮箱是否已存在
        if (dto.getEmail() != null && !dto.getEmail().isEmpty()) {
            count = this.lambdaQuery()
                    .eq(User::getEmail, dto.getEmail())
                    .count();
            if (count > 0) {
                throw BusinessException.of("邮箱已被注册");
            }
        }

        // 创建用户
        User user = new User();
        user.setUsername(dto.getUsername());
        user.setPassword(BCrypt.hashpw(dto.getPassword()));
        user.setNickname(dto.getNickname());
        user.setEmail(dto.getEmail());
        user.setPhone(dto.getPhone());
        user.setBalance(BigDecimal.ZERO);
        user.setStatus(1);
        user.setRole(0);
        user.setDeleted(0);

        this.save(user);
    }

    @Override
    public LoginVO login(LoginDTO dto) {
        // 查询用户
        User user = this.lambdaQuery()
                .eq(User::getUsername, dto.getUsername())
                .one();

        if (user == null) {
            throw BusinessException.of("用户名或密码错误");
        }

        // 验证密码
        if (!BCrypt.checkpw(dto.getPassword(), user.getPassword())) {
            throw BusinessException.of("用户名或密码错误");
        }

        // 检查用户状态
        if (user.getStatus() == 0) {
            throw BusinessException.of("账户已被禁用");
        }

        // 生成JWT Token
        String token = jwtUtil.generateToken(user.getId(), user.getUsername());

        // 构建返回对象
        UserVO userVO = BeanUtil.copyProperties(user, UserVO.class);
        return LoginVO.of(token, userVO);
    }

    @Override
    public UserVO getUserInfo(Long userId) {
        User user = this.getById(userId);
        if (user == null) {
            throw BusinessException.of("用户不存在");
        }
        return BeanUtil.copyProperties(user, UserVO.class);
    }

    @Override
    @Transactional
    public void updateUserInfo(Long userId, UserVO userVO) {
        User user = this.getById(userId);
        if (user == null) {
            throw BusinessException.of("用户不存在");
        }

        // 只允许更新部分字段
        user.setNickname(userVO.getNickname());
        user.setEmail(userVO.getEmail());
        user.setPhone(userVO.getPhone());
        user.setAvatar(userVO.getAvatar());

        this.updateById(user);
    }

    @Override
    @Transactional
    public void recharge(Long userId, BigDecimal amount) {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw BusinessException.of("充值金额必须大于0");
        }

        User user = this.getById(userId);
        if (user == null) {
            throw BusinessException.of("用户不存在");
        }

        user.setBalance(user.getBalance().add(amount));
        this.updateById(user);
    }

    @Override
    @Transactional
    public void changePassword(Long userId, String oldPassword, String newPassword) {
        User user = this.getById(userId);
        if (user == null) {
            throw BusinessException.of("用户不存在");
        }

        // 验证旧密码
        if (!BCrypt.checkpw(oldPassword, user.getPassword())) {
            throw BusinessException.of("原密码错误");
        }

        // 更新密码
        user.setPassword(BCrypt.hashpw(newPassword));
        this.updateById(user);
    }
}

