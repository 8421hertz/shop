package com.gamemarket.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.gamemarket.entity.Review;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

/**
 * 评价Mapper接口
 */
@Mapper
public interface ReviewMapper extends BaseMapper<Review> {

    /**
     * 获取卖家平均评分
     */
    @Select("SELECT AVG(rating) FROM t_review WHERE seller_id = #{sellerId} AND deleted = 0")
    Double getSellerAvgRating(Long sellerId);

    /**
     * 获取道具平均评分
     */
    @Select("SELECT AVG(rating) FROM t_review WHERE item_id = #{itemId} AND deleted = 0")
    Double getItemAvgRating(Long itemId);
}

