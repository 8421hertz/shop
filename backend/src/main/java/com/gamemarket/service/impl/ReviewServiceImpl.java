package com.gamemarket.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.gamemarket.common.BusinessException;
import com.gamemarket.dto.ReviewDTO;
import com.gamemarket.entity.Order;
import com.gamemarket.entity.Review;
import com.gamemarket.mapper.ReviewMapper;
import com.gamemarket.service.MessageService;
import com.gamemarket.service.OrderService;
import com.gamemarket.service.ReviewService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * 评价服务实现类
 */
@Service
@RequiredArgsConstructor
public class ReviewServiceImpl extends ServiceImpl<ReviewMapper, Review> implements ReviewService {

    private final OrderService orderService;
    private final MessageService messageService;

    @Override
    @Transactional
    public void createReview(Long buyerId, ReviewDTO dto) {
        // 检查订单是否存在
        Order order = orderService.getById(dto.getOrderId());
        if (order == null) {
            throw BusinessException.of("订单不存在");
        }

        // 检查是否是买家
        if (!order.getBuyerId().equals(buyerId)) {
            throw BusinessException.of("只有买家可以评价");
        }

        // 检查订单状态是否已完成
        if (order.getStatus() != 3) {
            throw BusinessException.of("只能评价已完成的订单");
        }

        // 检查是否已评价
        if (hasReviewed(dto.getOrderId())) {
            throw BusinessException.of("该订单已评价");
        }

        // 创建评价
        Review review = new Review();
        review.setOrderId(dto.getOrderId());
        review.setItemId(order.getItemId());
        review.setBuyerId(buyerId);
        review.setSellerId(order.getSellerId());
        review.setRating(dto.getRating());
        review.setContent(dto.getContent());
        review.setImages(dto.getImages());
        review.setDeleted(0);

        this.save(review);

        // 发送消息通知卖家
        messageService.sendReviewMessage(
                order.getSellerId(),
                "收到新评价",
                "您的商品\"" + order.getItemName() + "\"收到了" + dto.getRating() + "星评价",
                review.getId()
        );
    }

    @Override
    @Transactional
    public void replyReview(Long sellerId, Long reviewId, String reply) {
        Review review = this.getById(reviewId);
        if (review == null) {
            throw BusinessException.of("评价不存在");
        }

        if (!review.getSellerId().equals(sellerId)) {
            throw BusinessException.of("只有卖家可以回复");
        }

        if (review.getReply() != null && !review.getReply().isEmpty()) {
            throw BusinessException.of("已回复过，不能重复回复");
        }

        review.setReply(reply);
        review.setReplyTime(LocalDateTime.now());
        this.updateById(review);

        // 发送消息通知买家
        messageService.sendReviewMessage(
                review.getBuyerId(),
                "卖家回复了您的评价",
                reply,
                review.getId()
        );
    }

    @Override
    public Page<Review> getItemReviews(Long itemId, Integer pageNum, Integer pageSize) {
        Page<Review> page = new Page<>(pageNum, pageSize);
        return this.lambdaQuery()
                .eq(Review::getItemId, itemId)
                .orderByDesc(Review::getCreateTime)
                .page(page);
    }

    @Override
    public Page<Review> getSellerReviews(Long sellerId, Integer pageNum, Integer pageSize) {
        Page<Review> page = new Page<>(pageNum, pageSize);
        return this.lambdaQuery()
                .eq(Review::getSellerId, sellerId)
                .orderByDesc(Review::getCreateTime)
                .page(page);
    }

    @Override
    public Page<Review> getBuyerReviews(Long buyerId, Integer pageNum, Integer pageSize) {
        Page<Review> page = new Page<>(pageNum, pageSize);
        return this.lambdaQuery()
                .eq(Review::getBuyerId, buyerId)
                .orderByDesc(Review::getCreateTime)
                .page(page);
    }

    @Override
    public Double getSellerAvgRating(Long sellerId) {
        Double avg = baseMapper.getSellerAvgRating(sellerId);
        return avg != null ? Math.round(avg * 10) / 10.0 : 5.0;
    }

    @Override
    public Double getItemAvgRating(Long itemId) {
        Double avg = baseMapper.getItemAvgRating(itemId);
        return avg != null ? Math.round(avg * 10) / 10.0 : 5.0;
    }

    @Override
    public boolean hasReviewed(Long orderId) {
        return this.lambdaQuery()
                .eq(Review::getOrderId, orderId)
                .count() > 0;
    }
}

