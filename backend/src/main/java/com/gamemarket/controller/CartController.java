package com.gamemarket.controller;

import com.gamemarket.common.Result;
import com.gamemarket.dto.CartDTO;
import com.gamemarket.entity.Cart;
import com.gamemarket.service.CartService;
import com.gamemarket.util.UserContext;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 购物车控制器
 */
@RestController
@RequestMapping("/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;

    /**
     * 添加到购物车
     */
    @PostMapping("/add")
    public Result<Void> addToCart(@Valid @RequestBody CartDTO dto) {
        Long userId = UserContext.getUserId();
        cartService.addToCart(userId, dto);
        return Result.success("添加成功", null);
    }

    /**
     * 更新购物车数量
     */
    @PutMapping("/quantity/{id}")
    public Result<Void> updateQuantity(@PathVariable Long id, @RequestParam Integer quantity) {
        Long userId = UserContext.getUserId();
        cartService.updateQuantity(userId, id, quantity);
        return Result.success("更新成功", null);
    }

    /**
     * 删除购物车项
     */
    @DeleteMapping("/{id}")
    public Result<Void> removeFromCart(@PathVariable Long id) {
        Long userId = UserContext.getUserId();
        cartService.removeFromCart(userId, id);
        return Result.success("删除成功", null);
    }

    /**
     * 清空购物车
     */
    @DeleteMapping("/clear")
    public Result<Void> clearCart() {
        Long userId = UserContext.getUserId();
        cartService.clearCart(userId);
        return Result.success("购物车已清空", null);
    }

    /**
     * 获取购物车列表
     */
    @GetMapping("/list")
    public Result<List<Cart>> getCartList() {
        Long userId = UserContext.getUserId();
        List<Cart> cartList = cartService.getCartList(userId);
        return Result.success(cartList);
    }

    /**
     * 更新选中状态
     */
    @PutMapping("/select/{id}")
    public Result<Void> updateSelected(@PathVariable Long id, @RequestParam Boolean selected) {
        Long userId = UserContext.getUserId();
        cartService.updateSelected(userId, id, selected);
        return Result.success();
    }

    /**
     * 全选/取消全选
     */
    @PutMapping("/select-all")
    public Result<Void> selectAll(@RequestParam Boolean selected) {
        Long userId = UserContext.getUserId();
        cartService.selectAll(userId, selected);
        return Result.success();
    }
}

