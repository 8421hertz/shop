package com.gamemarket.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.gamemarket.common.BusinessException;
import com.gamemarket.dto.CartDTO;
import com.gamemarket.entity.Cart;
import com.gamemarket.entity.GameItem;
import com.gamemarket.mapper.CartMapper;
import com.gamemarket.service.CartService;
import com.gamemarket.service.GameItemService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 购物车服务实现类
 */
@Service
@RequiredArgsConstructor
public class CartServiceImpl extends ServiceImpl<CartMapper, Cart> implements CartService {

    private final GameItemService gameItemService;

    @Override
    @Transactional
    public void addToCart(Long userId, CartDTO dto) {
        // 验证道具是否存在
        GameItem item = gameItemService.getById(dto.getItemId());
        if (item == null || item.getStatus() != 1) {
            throw BusinessException.of("道具不存在或已下架");
        }

        // 检查是否已在购物车
        Cart existCart = this.lambdaQuery()
                .eq(Cart::getUserId, userId)
                .eq(Cart::getItemId, dto.getItemId())
                .one();

        if (existCart != null) {
            // 更新数量
            existCart.setQuantity(existCart.getQuantity() + dto.getQuantity());
            this.updateById(existCart);
        } else {
            // 新增购物车项
            Cart cart = new Cart();
            cart.setUserId(userId);
            cart.setItemId(dto.getItemId());
            cart.setQuantity(dto.getQuantity());
            cart.setSelected(true);
            this.save(cart);
        }
    }

    @Override
    @Transactional
    public void updateQuantity(Long userId, Long cartId, Integer quantity) {
        Cart cart = this.getById(cartId);
        if (cart == null || !cart.getUserId().equals(userId)) {
            throw BusinessException.of("购物车项不存在");
        }

        if (quantity <= 0) {
            this.removeById(cartId);
        } else {
            cart.setQuantity(quantity);
            this.updateById(cart);
        }
    }

    @Override
    @Transactional
    public void removeFromCart(Long userId, Long cartId) {
        Cart cart = this.getById(cartId);
        if (cart == null || !cart.getUserId().equals(userId)) {
            throw BusinessException.of("购物车项不存在");
        }
        this.removeById(cartId);
    }

    @Override
    @Transactional
    public void clearCart(Long userId) {
        this.lambdaUpdate()
                .eq(Cart::getUserId, userId)
                .remove();
    }

    @Override
    public List<Cart> getCartList(Long userId) {
        return this.lambdaQuery()
                .eq(Cart::getUserId, userId)
                .orderByDesc(Cart::getCreateTime)
                .list();
    }

    @Override
    @Transactional
    public void updateSelected(Long userId, Long cartId, Boolean selected) {
        Cart cart = this.getById(cartId);
        if (cart == null || !cart.getUserId().equals(userId)) {
            throw BusinessException.of("购物车项不存在");
        }

        cart.setSelected(selected);
        this.updateById(cart);
    }

    @Override
    @Transactional
    public void selectAll(Long userId, Boolean selected) {
        this.lambdaUpdate()
                .eq(Cart::getUserId, userId)
                .set(Cart::getSelected, selected)
                .update();
    }
}

