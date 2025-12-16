package com.gamemarket.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.gamemarket.dto.CartDTO;
import com.gamemarket.entity.Cart;

import java.util.List;

/**
 * 购物车服务接口
 */
public interface CartService extends IService<Cart> {

    /**
     * 添加到购物车
     */
    void addToCart(Long userId, CartDTO dto);

    /**
     * 更新购物车数量
     */
    void updateQuantity(Long userId, Long cartId, Integer quantity);

    /**
     * 删除购物车项
     */
    void removeFromCart(Long userId, Long cartId);

    /**
     * 清空购物车
     */
    void clearCart(Long userId);

    /**
     * 获取购物车列表
     */
    List<Cart> getCartList(Long userId);

    /**
     * 更新选中状态
     */
    void updateSelected(Long userId, Long cartId, Boolean selected);

    /**
     * 全选/取消全选
     */
    void selectAll(Long userId, Boolean selected);
}

