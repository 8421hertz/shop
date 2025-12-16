package com.gamemarket.dto;

import lombok.Data;

/**
 * 登录响应VO
 */
@Data
public class LoginVO {

    private String token;
    private UserVO user;

    public static LoginVO of(String token, UserVO user) {
        LoginVO vo = new LoginVO();
        vo.setToken(token);
        vo.setUser(user);
        return vo;
    }
}

