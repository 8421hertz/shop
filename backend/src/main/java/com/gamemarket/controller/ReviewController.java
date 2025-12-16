package com.gamemarket.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.gamemarket.common.PageResult;
import com.gamemarket.common.Result;
import com.gamemarket.dto.ReviewDTO;
import com.gamemarket.entity.Review;
import com.gamemarket.service.ReviewService;
import com.gamemarket.util.UserContext;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 评价控制器
 */
@RestController
@RequestMapping("/review")
@RequiredArgsConstructor
public class ReviewController {

    private final ReviewService reviewService;

    /**
     * 创建评价
     */
    @PostMapping("/create")
    public Result<Void> createReview(@Valid @RequestBody ReviewDTO dto) {
        Long userId = UserContext.getUserId();
        reviewService.createReview(userId, dto);
        return Result.success("评价成功", null);
    }

    /**
     * 卖家回复评价
     */
    @PostMapping("/reply/{id}")
    public Result<Void> replyReview(@PathVariable Long id, @RequestParam String reply) {
        Long userId = UserContext.getUserId();
        reviewService.replyReview(userId, id, reply);
        return Result.success("回复成功", null);
    }

    /**
     * 获取道具评价列表（公开接口）
     */
    @GetMapping("/item/{itemId}")
    public Result<PageResult<Review>> getItemReviews(
            @PathVariable Long itemId,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        Page<Review> page = reviewService.getItemReviews(itemId, pageNum, pageSize);
        return Result.success(PageResult.of(page));
    }

    /**
     * 获取道具平均评分（公开接口）
     */
    @GetMapping("/item/{itemId}/rating")
    public Result<Double> getItemRating(@PathVariable Long itemId) {
        Double rating = reviewService.getItemAvgRating(itemId);
        return Result.success(rating);
    }

    /**
     * 获取卖家评价列表
     */
    @GetMapping("/seller/{sellerId}")
    public Result<PageResult<Review>> getSellerReviews(
            @PathVariable Long sellerId,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        Page<Review> page = reviewService.getSellerReviews(sellerId, pageNum, pageSize);
        return Result.success(PageResult.of(page));
    }

    /**
     * 获取卖家平均评分
     */
    @GetMapping("/seller/{sellerId}/rating")
    public Result<Double> getSellerRating(@PathVariable Long sellerId) {
        Double rating = reviewService.getSellerAvgRating(sellerId);
        return Result.success(rating);
    }

    /**
     * 获取我发出的评价
     */
    @GetMapping("/my")
    public Result<PageResult<Review>> getMyReviews(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        Long userId = UserContext.getUserId();
        Page<Review> page = reviewService.getBuyerReviews(userId, pageNum, pageSize);
        return Result.success(PageResult.of(page));
    }

    /**
     * 获取收到的评价（卖家）
     */
    @GetMapping("/received")
    public Result<PageResult<Review>> getReceivedReviews(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        Long userId = UserContext.getUserId();
        Page<Review> page = reviewService.getSellerReviews(userId, pageNum, pageSize);
        return Result.success(PageResult.of(page));
    }

    /**
     * 检查订单是否已评价
     */
    @GetMapping("/check/{orderId}")
    public Result<Boolean> checkReviewed(@PathVariable Long orderId) {
        boolean reviewed = reviewService.hasReviewed(orderId);
        return Result.success(reviewed);
    }
}

