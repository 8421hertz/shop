package com.gamemarket.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 用户视图对象（不包含敏感信息）
 */
@Data
public class UserVO {

    private Long id;
    private String username;
    private String nickname;
    private String email;
    private String phone;
    private String avatar;
    private BigDecimal balance;
    private Integer role;
    private LocalDateTime createTime;
}

