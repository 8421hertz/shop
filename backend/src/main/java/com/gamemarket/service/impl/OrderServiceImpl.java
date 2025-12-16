package com.gamemarket.service.impl;

import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.gamemarket.common.BusinessException;
import com.gamemarket.dto.OrderDTO;
import com.gamemarket.entity.GameItem;
import com.gamemarket.entity.Order;
import com.gamemarket.entity.User;
import com.gamemarket.mapper.OrderMapper;
import com.gamemarket.service.GameItemService;
import com.gamemarket.service.OrderService;
import com.gamemarket.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 订单服务实现类
 */
@Service
@RequiredArgsConstructor
public class OrderServiceImpl extends ServiceImpl<OrderMapper, Order> implements OrderService {

    private final GameItemService gameItemService;
    private final UserService userService;

    @Override
    @Transactional
    public Order createOrder(Long buyerId, OrderDTO dto) {
        // 获取道具信息
        GameItem item = gameItemService.getById(dto.getItemId());
        if (item == null) {
            throw BusinessException.of("道具不存在");
        }

        if (item.getStatus() != 1) {
            throw BusinessException.of("道具已下架");
        }

        if (item.getStock() < dto.getQuantity()) {
            throw BusinessException.of("库存不足");
        }

        // 不能购买自己的道具
        if (item.getSellerId().equals(buyerId)) {
            throw BusinessException.of("不能购买自己发布的道具");
        }

        // 计算总金额
        BigDecimal totalAmount = item.getPrice().multiply(new BigDecimal(dto.getQuantity()));

        // 创建订单
        Order order = new Order();
        order.setOrderNo(IdUtil.getSnowflakeNextIdStr());
        order.setBuyerId(buyerId);
        order.setSellerId(item.getSellerId());
        order.setItemId(item.getId());
        order.setItemName(item.getName());
        order.setItemImage(item.getImage());
        order.setQuantity(dto.getQuantity());
        order.setUnitPrice(item.getPrice());
        order.setTotalAmount(totalAmount);
        order.setStatus(0);  // 待付款
        order.setRemark(dto.getRemark());
        order.setDeleted(0);

        this.save(order);

        // 扣减库存
        item.setStock(item.getStock() - dto.getQuantity());
        if (item.getStock() == 0) {
            item.setStatus(2);  // 已售完
        }
        gameItemService.updateById(item);

        return order;
    }

    @Override
    @Transactional
    public void payOrder(Long buyerId, Long orderId) {
        Order order = this.getById(orderId);
        if (order == null) {
            throw BusinessException.of("订单不存在");
        }

        if (!order.getBuyerId().equals(buyerId)) {
            throw BusinessException.of("无权操作此订单");
        }

        if (order.getStatus() != 0) {
            throw BusinessException.of("订单状态不正确");
        }

        // 检查余额
        User buyer = userService.getById(buyerId);
        if (buyer.getBalance().compareTo(order.getTotalAmount()) < 0) {
            throw BusinessException.of("余额不足");
        }

        // 扣减买家余额
        buyer.setBalance(buyer.getBalance().subtract(order.getTotalAmount()));
        userService.updateById(buyer);

        // 更新订单状态
        order.setStatus(1);  // 已付款
        order.setPayTime(LocalDateTime.now());
        this.updateById(order);
    }

    @Override
    @Transactional
    public void cancelOrder(Long userId, Long orderId) {
        Order order = this.getById(orderId);
        if (order == null) {
            throw BusinessException.of("订单不存在");
        }

        // 买家或卖家都可以取消
        if (!order.getBuyerId().equals(userId) && !order.getSellerId().equals(userId)) {
            throw BusinessException.of("无权操作此订单");
        }

        if (order.getStatus() != 0) {
            throw BusinessException.of("只能取消待付款订单");
        }

        // 恢复库存
        GameItem item = gameItemService.getById(order.getItemId());
        if (item != null) {
            item.setStock(item.getStock() + order.getQuantity());
            if (item.getStatus() == 2) {
                item.setStatus(1);  // 恢复在售状态
            }
            gameItemService.updateById(item);
        }

        // 更新订单状态
        order.setStatus(4);  // 已取消
        this.updateById(order);
    }

    @Override
    @Transactional
    public void confirmOrder(Long buyerId, Long orderId) {
        Order order = this.getById(orderId);
        if (order == null) {
            throw BusinessException.of("订单不存在");
        }

        if (!order.getBuyerId().equals(buyerId)) {
            throw BusinessException.of("无权操作此订单");
        }

        if (order.getStatus() != 2) {
            throw BusinessException.of("订单状态不正确");
        }

        // 给卖家加钱
        User seller = userService.getById(order.getSellerId());
        seller.setBalance(seller.getBalance().add(order.getTotalAmount()));
        userService.updateById(seller);

        // 增加销量
        GameItem item = gameItemService.getById(order.getItemId());
        if (item != null) {
            item.setSales(item.getSales() + order.getQuantity());
            gameItemService.updateById(item);
        }

        // 更新订单状态
        order.setStatus(3);  // 已完成
        order.setFinishTime(LocalDateTime.now());
        this.updateById(order);
    }

    @Override
    @Transactional
    public void deliverOrder(Long sellerId, Long orderId) {
        Order order = this.getById(orderId);
        if (order == null) {
            throw BusinessException.of("订单不存在");
        }

        if (!order.getSellerId().equals(sellerId)) {
            throw BusinessException.of("无权操作此订单");
        }

        if (order.getStatus() != 1) {
            throw BusinessException.of("订单状态不正确");
        }

        // 更新订单状态
        order.setStatus(2);  // 已发货
        this.updateById(order);
    }

    @Override
    public Page<Order> getBuyerOrders(Long buyerId, Integer pageNum, Integer pageSize, Integer status) {
        Page<Order> page = new Page<>(pageNum, pageSize);
        return this.lambdaQuery()
                .eq(Order::getBuyerId, buyerId)
                .eq(status != null, Order::getStatus, status)
                .orderByDesc(Order::getCreateTime)
                .page(page);
    }

    @Override
    public Page<Order> getSellerOrders(Long sellerId, Integer pageNum, Integer pageSize, Integer status) {
        Page<Order> page = new Page<>(pageNum, pageSize);
        return this.lambdaQuery()
                .eq(Order::getSellerId, sellerId)
                .eq(status != null, Order::getStatus, status)
                .orderByDesc(Order::getCreateTime)
                .page(page);
    }

    @Override
    public Order getOrderDetail(Long userId, Long orderId) {
        Order order = this.getById(orderId);
        if (order == null) {
            throw BusinessException.of("订单不存在");
        }

        // 验证权限
        if (!order.getBuyerId().equals(userId) && !order.getSellerId().equals(userId)) {
            throw BusinessException.of("无权查看此订单");
        }

        return order;
    }
}

