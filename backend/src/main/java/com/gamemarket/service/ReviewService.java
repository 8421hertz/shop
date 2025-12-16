package com.gamemarket.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.gamemarket.dto.ReviewDTO;
import com.gamemarket.entity.Review;

/**
 * 评价服务接口
 */
public interface ReviewService extends IService<Review> {

    /**
     * 创建评价
     */
    void createReview(Long buyerId, ReviewDTO dto);

    /**
     * 卖家回复评价
     */
    void replyReview(Long sellerId, Long reviewId, String reply);

    /**
     * 获取道具评价列表
     */
    Page<Review> getItemReviews(Long itemId, Integer pageNum, Integer pageSize);

    /**
     * 获取卖家收到的评价
     */
    Page<Review> getSellerReviews(Long sellerId, Integer pageNum, Integer pageSize);

    /**
     * 获取买家发出的评价
     */
    Page<Review> getBuyerReviews(Long buyerId, Integer pageNum, Integer pageSize);

    /**
     * 获取卖家平均评分
     */
    Double getSellerAvgRating(Long sellerId);

    /**
     * 获取道具平均评分
     */
    Double getItemAvgRating(Long itemId);

    /**
     * 检查订单是否已评价
     */
    boolean hasReviewed(Long orderId);
}

