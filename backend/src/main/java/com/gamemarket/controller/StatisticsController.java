package com.gamemarket.controller;

import com.gamemarket.common.Result;
import com.gamemarket.service.StatisticsService;
import com.gamemarket.util.UserContext;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 统计报表控制器
 */
@RestController
@RequestMapping("/statistics")
@RequiredArgsConstructor
public class StatisticsController {

    private final StatisticsService statisticsService;

    /**
     * 获取平台概览数据（管理员）
     */
    @GetMapping("/overview")
    public Result<Map<String, Object>> getPlatformOverview() {
        Map<String, Object> data = statisticsService.getPlatformOverview();
        return Result.success(data);
    }

    /**
     * 获取销售趋势
     */
    @GetMapping("/sales-trend")
    public Result<List<Map<String, Object>>> getSalesTrend(
            @RequestParam(defaultValue = "7") Integer days) {
        List<Map<String, Object>> data = statisticsService.getSalesTrend(days);
        return Result.success(data);
    }

    /**
     * 获取热门游戏排行
     */
    @GetMapping("/hot-games")
    public Result<List<Map<String, Object>>> getHotGamesRanking(
            @RequestParam(defaultValue = "10") Integer limit) {
        List<Map<String, Object>> data = statisticsService.getHotGamesRanking(limit);
        return Result.success(data);
    }

    /**
     * 获取热门道具排行
     */
    @GetMapping("/hot-items")
    public Result<List<Map<String, Object>>> getHotItemsRanking(
            @RequestParam(defaultValue = "10") Integer limit) {
        List<Map<String, Object>> data = statisticsService.getHotItemsRanking(limit);
        return Result.success(data);
    }

    /**
     * 获取卖家排行榜
     */
    @GetMapping("/top-sellers")
    public Result<List<Map<String, Object>>> getTopSellers(
            @RequestParam(defaultValue = "10") Integer limit) {
        List<Map<String, Object>> data = statisticsService.getTopSellers(limit);
        return Result.success(data);
    }

    /**
     * 获取用户增长趋势
     */
    @GetMapping("/user-growth")
    public Result<List<Map<String, Object>>> getUserGrowthTrend(
            @RequestParam(defaultValue = "7") Integer days) {
        List<Map<String, Object>> data = statisticsService.getUserGrowthTrend(days);
        return Result.success(data);
    }

    /**
     * 获取订单状态分布
     */
    @GetMapping("/order-status")
    public Result<List<Map<String, Object>>> getOrderStatusDistribution() {
        List<Map<String, Object>> data = statisticsService.getOrderStatusDistribution();
        return Result.success(data);
    }

    /**
     * 获取卖家统计数据（我的店铺）
     */
    @GetMapping("/seller")
    public Result<Map<String, Object>> getSellerStatistics() {
        Long userId = UserContext.getUserId();
        Map<String, Object> data = statisticsService.getSellerStatistics(userId);
        return Result.success(data);
    }
}

