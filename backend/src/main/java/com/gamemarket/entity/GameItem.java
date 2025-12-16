package com.gamemarket.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 游戏道具实体类
 */
@Data
@TableName("t_game_item")
public class GameItem {

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 道具名称
     */
    private String name;

    /**
     * 道具描述
     */
    private String description;

    /**
     * 道具图片
     */
    private String image;

    /**
     * 所属游戏
     */
    private String gameName;

    /**
     * 游戏分类ID
     */
    private Long categoryId;

    /**
     * 道具价格
     */
    private BigDecimal price;

    /**
     * 原价（用于显示折扣）
     */
    private BigDecimal originalPrice;

    /**
     * 库存数量
     */
    private Integer stock;

    /**
     * 销量
     */
    private Integer sales;

    /**
     * 卖家用户ID
     */
    private Long sellerId;

    /**
     * 道具状态：0-下架，1-在售，2-已售完
     */
    private Integer status;

    /**
     * 道具等级/稀有度
     */
    private String rarity;

    /**
     * 服务器/区服
     */
    private String serverName;

    /**
     * 逻辑删除
     */
    @TableLogic
    private Integer deleted;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}

