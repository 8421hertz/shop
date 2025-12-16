package com.gamemarket.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.gamemarket.common.PageResult;
import com.gamemarket.common.Result;
import com.gamemarket.dto.OrderDTO;
import com.gamemarket.entity.Order;
import com.gamemarket.service.OrderService;
import com.gamemarket.util.UserContext;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 订单控制器
 */
@RestController
@RequestMapping("/order")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    /**
     * 创建订单
     */
    @PostMapping("/create")
    public Result<Order> createOrder(@Valid @RequestBody OrderDTO dto) {
        Long buyerId = UserContext.getUserId();
        Order order = orderService.createOrder(buyerId, dto);
        return Result.success("订单创建成功", order);
    }

    /**
     * 支付订单
     */
    @PostMapping("/pay/{id}")
    public Result<Void> payOrder(@PathVariable Long id) {
        Long buyerId = UserContext.getUserId();
        orderService.payOrder(buyerId, id);
        return Result.success("支付成功", null);
    }

    /**
     * 取消订单
     */
    @PostMapping("/cancel/{id}")
    public Result<Void> cancelOrder(@PathVariable Long id) {
        Long userId = UserContext.getUserId();
        orderService.cancelOrder(userId, id);
        return Result.success("订单已取消", null);
    }

    /**
     * 确认收货
     */
    @PostMapping("/confirm/{id}")
    public Result<Void> confirmOrder(@PathVariable Long id) {
        Long buyerId = UserContext.getUserId();
        orderService.confirmOrder(buyerId, id);
        return Result.success("确认收货成功", null);
    }

    /**
     * 卖家发货
     */
    @PostMapping("/deliver/{id}")
    public Result<Void> deliverOrder(@PathVariable Long id) {
        Long sellerId = UserContext.getUserId();
        orderService.deliverOrder(sellerId, id);
        return Result.success("发货成功", null);
    }

    /**
     * 获取我的购买订单
     */
    @GetMapping("/buy")
    public Result<PageResult<Order>> getBuyerOrders(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Integer status) {
        Long buyerId = UserContext.getUserId();
        Page<Order> page = orderService.getBuyerOrders(buyerId, pageNum, pageSize, status);
        return Result.success(PageResult.of(page));
    }

    /**
     * 获取我的销售订单
     */
    @GetMapping("/sell")
    public Result<PageResult<Order>> getSellerOrders(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Integer status) {
        Long sellerId = UserContext.getUserId();
        Page<Order> page = orderService.getSellerOrders(sellerId, pageNum, pageSize, status);
        return Result.success(PageResult.of(page));
    }

    /**
     * 获取订单详情
     */
    @GetMapping("/detail/{id}")
    public Result<Order> getOrderDetail(@PathVariable Long id) {
        Long userId = UserContext.getUserId();
        Order order = orderService.getOrderDetail(userId, id);
        return Result.success(order);
    }
}

