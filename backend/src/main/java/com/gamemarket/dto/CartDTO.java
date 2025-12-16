package com.gamemarket.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 购物车DTO
 */
@Data
public class CartDTO {

    @NotNull(message = "道具ID不能为空")
    private Long itemId;

    @NotNull(message = "数量不能为空")
    @Min(value = 1, message = "数量必须大于0")
    private Integer quantity;
}

