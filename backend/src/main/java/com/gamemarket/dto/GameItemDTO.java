package com.gamemarket.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.math.BigDecimal;

/**
 * 游戏道具DTO
 */
@Data
public class GameItemDTO {

    private Long id;

    @NotBlank(message = "道具名称不能为空")
    private String name;

    private String description;

    private String image;

    @NotBlank(message = "所属游戏不能为空")
    private String gameName;

    private Long categoryId;

    @NotNull(message = "价格不能为空")
    @DecimalMin(value = "0.01", message = "价格必须大于0")
    private BigDecimal price;

    private BigDecimal originalPrice;

    @NotNull(message = "库存不能为空")
    @Min(value = 1, message = "库存必须大于0")
    private Integer stock;

    private String rarity;

    private String serverName;
}

