package com.gamemarket.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.gamemarket.dto.OrderDTO;
import com.gamemarket.entity.Order;

/**
 * 订单服务接口
 */
public interface OrderService extends IService<Order> {

    /**
     * 创建订单
     */
    Order createOrder(Long buyerId, OrderDTO dto);

    /**
     * 支付订单
     */
    void payOrder(Long buyerId, Long orderId);

    /**
     * 取消订单
     */
    void cancelOrder(Long userId, Long orderId);

    /**
     * 确认收货（完成订单）
     */
    void confirmOrder(Long buyerId, Long orderId);

    /**
     * 卖家发货
     */
    void deliverOrder(Long sellerId, Long orderId);

    /**
     * 获取买家订单列表
     */
    Page<Order> getBuyerOrders(Long buyerId, Integer pageNum, Integer pageSize, Integer status);

    /**
     * 获取卖家订单列表
     */
    Page<Order> getSellerOrders(Long sellerId, Integer pageNum, Integer pageSize, Integer status);

    /**
     * 获取订单详情
     */
    Order getOrderDetail(Long userId, Long orderId);
}

