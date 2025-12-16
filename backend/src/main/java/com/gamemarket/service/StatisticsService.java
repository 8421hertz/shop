package com.gamemarket.service;

import java.util.List;
import java.util.Map;

/**
 * 统计报表服务接口
 */
public interface StatisticsService {

    /**
     * 获取平台概览数据
     */
    Map<String, Object> getPlatformOverview();

    /**
     * 获取销售趋势（最近N天）
     */
    List<Map<String, Object>> getSalesTrend(Integer days);

    /**
     * 获取热门游戏排行
     */
    List<Map<String, Object>> getHotGamesRanking(Integer limit);

    /**
     * 获取热门道具排行
     */
    List<Map<String, Object>> getHotItemsRanking(Integer limit);

    /**
     * 获取卖家排行榜
     */
    List<Map<String, Object>> getTopSellers(Integer limit);

    /**
     * 获取用户增长趋势
     */
    List<Map<String, Object>> getUserGrowthTrend(Integer days);

    /**
     * 获取订单状态分布
     */
    List<Map<String, Object>> getOrderStatusDistribution();

    /**
     * 获取卖家统计数据
     */
    Map<String, Object> getSellerStatistics(Long sellerId);
}

