package com.gamemarket.service.impl;

import com.gamemarket.entity.GameItem;
import com.gamemarket.entity.Order;
import com.gamemarket.entity.User;
import com.gamemarket.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 统计报表服务实现类
 */
@Service
@RequiredArgsConstructor
public class StatisticsServiceImpl implements StatisticsService {

    private final UserService userService;
    private final GameItemService gameItemService;
    private final OrderService orderService;
    private final ReviewService reviewService;

    @Override
    public Map<String, Object> getPlatformOverview() {
        Map<String, Object> result = new HashMap<>();

        // 用户总数
        long totalUsers = userService.count();
        result.put("totalUsers", totalUsers);

        // 道具总数
        long totalItems = gameItemService.count();
        result.put("totalItems", totalItems);

        // 在售道具数
        long onSaleItems = gameItemService.lambdaQuery().eq(GameItem::getStatus, 1).count();
        result.put("onSaleItems", onSaleItems);

        // 订单总数
        long totalOrders = orderService.count();
        result.put("totalOrders", totalOrders);

        // 已完成订单数
        long completedOrders = orderService.lambdaQuery().eq(Order::getStatus, 3).count();
        result.put("completedOrders", completedOrders);

        // 总交易额
        List<Order> completedOrderList = orderService.lambdaQuery()
                .eq(Order::getStatus, 3)
                .list();
        BigDecimal totalAmount = completedOrderList.stream()
                .map(Order::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        result.put("totalAmount", totalAmount);

        // 今日新增用户
        long todayUsers = userService.lambdaQuery()
                .ge(User::getCreateTime, LocalDate.now().atStartOfDay())
                .count();
        result.put("todayUsers", todayUsers);

        // 今日新增订单
        long todayOrders = orderService.lambdaQuery()
                .ge(Order::getCreateTime, LocalDate.now().atStartOfDay())
                .count();
        result.put("todayOrders", todayOrders);

        // 今日交易额
        List<Order> todayCompletedOrders = orderService.lambdaQuery()
                .eq(Order::getStatus, 3)
                .ge(Order::getFinishTime, LocalDate.now().atStartOfDay())
                .list();
        BigDecimal todayAmount = todayCompletedOrders.stream()
                .map(Order::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        result.put("todayAmount", todayAmount);

        return result;
    }

    @Override
    public List<Map<String, Object>> getSalesTrend(Integer days) {
        List<Map<String, Object>> result = new ArrayList<>();
        LocalDate today = LocalDate.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MM-dd");

        for (int i = days - 1; i >= 0; i--) {
            LocalDate date = today.minusDays(i);
            LocalDateTime start = date.atStartOfDay();
            LocalDateTime end = date.plusDays(1).atStartOfDay();

            // 当天完成的订单
            List<Order> dailyOrders = orderService.lambdaQuery()
                    .eq(Order::getStatus, 3)
                    .ge(Order::getFinishTime, start)
                    .lt(Order::getFinishTime, end)
                    .list();

            BigDecimal dailyAmount = dailyOrders.stream()
                    .map(Order::getTotalAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            Map<String, Object> dayData = new HashMap<>();
            dayData.put("date", date.format(formatter));
            dayData.put("orders", dailyOrders.size());
            dayData.put("amount", dailyAmount);
            result.add(dayData);
        }

        return result;
    }

    @Override
    public List<Map<String, Object>> getHotGamesRanking(Integer limit) {
        // 按游戏名称统计销量
        List<GameItem> items = gameItemService.list();
        Map<String, Integer> gameSales = items.stream()
                .collect(Collectors.groupingBy(
                        GameItem::getGameName,
                        Collectors.summingInt(item -> item.getSales() != null ? item.getSales() : 0)
                ));

        return gameSales.entrySet().stream()
                .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
                .limit(limit)
                .map(entry -> {
                    Map<String, Object> map = new HashMap<>();
                    map.put("gameName", entry.getKey());
                    map.put("sales", entry.getValue());
                    return map;
                })
                .collect(Collectors.toList());
    }

    @Override
    public List<Map<String, Object>> getHotItemsRanking(Integer limit) {
        List<GameItem> items = gameItemService.lambdaQuery()
                .orderByDesc(GameItem::getSales)
                .last("LIMIT " + limit)
                .list();

        return items.stream().map(item -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", item.getId());
            map.put("name", item.getName());
            map.put("gameName", item.getGameName());
            map.put("sales", item.getSales());
            map.put("price", item.getPrice());
            return map;
        }).collect(Collectors.toList());
    }

    @Override
    public List<Map<String, Object>> getTopSellers(Integer limit) {
        // 统计每个卖家的销售额
        List<Order> completedOrders = orderService.lambdaQuery()
                .eq(Order::getStatus, 3)
                .list();

        Map<Long, BigDecimal> sellerSales = completedOrders.stream()
                .collect(Collectors.groupingBy(
                        Order::getSellerId,
                        Collectors.reducing(BigDecimal.ZERO, Order::getTotalAmount, BigDecimal::add)
                ));

        return sellerSales.entrySet().stream()
                .sorted(Map.Entry.<Long, BigDecimal>comparingByValue().reversed())
                .limit(limit)
                .map(entry -> {
                    User seller = userService.getById(entry.getKey());
                    Map<String, Object> map = new HashMap<>();
                    map.put("sellerId", entry.getKey());
                    map.put("nickname", seller != null ? seller.getNickname() : "未知");
                    map.put("totalSales", entry.getValue());
                    map.put("rating", reviewService.getSellerAvgRating(entry.getKey()));
                    return map;
                })
                .collect(Collectors.toList());
    }

    @Override
    public List<Map<String, Object>> getUserGrowthTrend(Integer days) {
        List<Map<String, Object>> result = new ArrayList<>();
        LocalDate today = LocalDate.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MM-dd");

        for (int i = days - 1; i >= 0; i--) {
            LocalDate date = today.minusDays(i);
            LocalDateTime start = date.atStartOfDay();
            LocalDateTime end = date.plusDays(1).atStartOfDay();

            long dailyUsers = userService.lambdaQuery()
                    .ge(User::getCreateTime, start)
                    .lt(User::getCreateTime, end)
                    .count();

            Map<String, Object> dayData = new HashMap<>();
            dayData.put("date", date.format(formatter));
            dayData.put("newUsers", dailyUsers);
            result.add(dayData);
        }

        return result;
    }

    @Override
    public List<Map<String, Object>> getOrderStatusDistribution() {
        List<Map<String, Object>> result = new ArrayList<>();
        String[] statusNames = {"待付款", "已付款", "已发货", "已完成", "已取消", "退款中", "已退款"};

        for (int i = 0; i <= 6; i++) {
            long count = orderService.lambdaQuery().eq(Order::getStatus, i).count();
            Map<String, Object> item = new HashMap<>();
            item.put("status", i);
            item.put("name", statusNames[i]);
            item.put("count", count);
            result.add(item);
        }

        return result;
    }

    @Override
    public Map<String, Object> getSellerStatistics(Long sellerId) {
        Map<String, Object> result = new HashMap<>();

        // 道具数量
        long itemCount = gameItemService.lambdaQuery()
                .eq(GameItem::getSellerId, sellerId)
                .count();
        result.put("itemCount", itemCount);

        // 在售道具
        long onSaleCount = gameItemService.lambdaQuery()
                .eq(GameItem::getSellerId, sellerId)
                .eq(GameItem::getStatus, 1)
                .count();
        result.put("onSaleCount", onSaleCount);

        // 总销量
        List<GameItem> items = gameItemService.lambdaQuery()
                .eq(GameItem::getSellerId, sellerId)
                .list();
        int totalSales = items.stream()
                .mapToInt(item -> item.getSales() != null ? item.getSales() : 0)
                .sum();
        result.put("totalSales", totalSales);

        // 总销售额
        List<Order> orders = orderService.lambdaQuery()
                .eq(Order::getSellerId, sellerId)
                .eq(Order::getStatus, 3)
                .list();
        BigDecimal totalAmount = orders.stream()
                .map(Order::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        result.put("totalAmount", totalAmount);

        // 订单数
        result.put("orderCount", orders.size());

        // 平均评分
        Double avgRating = reviewService.getSellerAvgRating(sellerId);
        result.put("avgRating", avgRating);

        // 待处理订单（已付款未发货）
        long pendingOrders = orderService.lambdaQuery()
                .eq(Order::getSellerId, sellerId)
                .eq(Order::getStatus, 1)
                .count();
        result.put("pendingOrders", pendingOrders);

        return result;
    }
}

