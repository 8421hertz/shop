package com.gamemarket.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.gamemarket.common.BusinessException;
import com.gamemarket.common.PageResult;
import com.gamemarket.common.Result;
import com.gamemarket.entity.*;
import com.gamemarket.service.*;
import com.gamemarket.util.UserContext;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 管理后台控制器
 */
@RestController
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminController {

    private final UserService userService;
    private final GameItemService gameItemService;
    private final OrderService orderService;
    private final CategoryService categoryService;
    private final MessageService messageService;

    /**
     * 检查管理员权限
     */
    private void checkAdmin() {
        Long userId = UserContext.getUserId();
        User user = userService.getById(userId);
        if (user == null || user.getRole() != 1) {
            throw BusinessException.of(403, "需要管理员权限");
        }
    }

    // ========== 用户管理 ==========

    /**
     * 获取用户列表
     */
    @GetMapping("/users")
    public Result<PageResult<User>> getUsers(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer status) {
        checkAdmin();
        Page<User> page = new Page<>(pageNum, pageSize);
        Page<User> result = userService.lambdaQuery()
                .like(keyword != null, User::getUsername, keyword)
                .or()
                .like(keyword != null, User::getNickname, keyword)
                .eq(status != null, User::getStatus, status)
                .orderByDesc(User::getCreateTime)
                .page(page);
        return Result.success(PageResult.of(result));
    }

    /**
     * 禁用用户
     */
    @PostMapping("/users/{id}/disable")
    public Result<Void> disableUser(@PathVariable Long id) {
        checkAdmin();
        User user = userService.getById(id);
        if (user == null) {
            throw BusinessException.of("用户不存在");
        }
        user.setStatus(0);
        userService.updateById(user);
        return Result.success("用户已禁用", null);
    }

    /**
     * 启用用户
     */
    @PostMapping("/users/{id}/enable")
    public Result<Void> enableUser(@PathVariable Long id) {
        checkAdmin();
        User user = userService.getById(id);
        if (user == null) {
            throw BusinessException.of("用户不存在");
        }
        user.setStatus(1);
        userService.updateById(user);
        return Result.success("用户已启用", null);
    }

    // ========== 道具管理 ==========

    /**
     * 获取所有道具列表
     */
    @GetMapping("/items")
    public Result<PageResult<GameItem>> getItems(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer status) {
        checkAdmin();
        Page<GameItem> page = new Page<>(pageNum, pageSize);
        Page<GameItem> result = gameItemService.lambdaQuery()
                .like(keyword != null, GameItem::getName, keyword)
                .eq(status != null, GameItem::getStatus, status)
                .orderByDesc(GameItem::getCreateTime)
                .page(page);
        return Result.success(PageResult.of(result));
    }

    /**
     * 强制下架道具
     */
    @PostMapping("/items/{id}/off-shelf")
    public Result<Void> forceOffShelf(@PathVariable Long id) {
        checkAdmin();
        GameItem item = gameItemService.getById(id);
        if (item == null) {
            throw BusinessException.of("道具不存在");
        }
        item.setStatus(0);
        gameItemService.updateById(item);

        // 通知卖家
        messageService.sendSystemMessage(
                item.getSellerId(),
                "道具被下架",
                "您的道具\"" + item.getName() + "\"因违规已被管理员下架"
        );

        return Result.success("道具已下架", null);
    }

    /**
     * 删除道具
     */
    @DeleteMapping("/items/{id}")
    public Result<Void> deleteItem(@PathVariable Long id) {
        checkAdmin();
        GameItem item = gameItemService.getById(id);
        if (item == null) {
            throw BusinessException.of("道具不存在");
        }

        gameItemService.removeById(id);

        messageService.sendSystemMessage(
                item.getSellerId(),
                "道具被删除",
                "您的道具\"" + item.getName() + "\"因违规已被管理员删除"
        );

        return Result.success("道具已删除", null);
    }

    // ========== 订单管理 ==========

    /**
     * 获取所有订单列表
     */
    @GetMapping("/orders")
    public Result<PageResult<Order>> getOrders(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Integer status) {
        checkAdmin();
        Page<Order> page = new Page<>(pageNum, pageSize);
        Page<Order> result = orderService.lambdaQuery()
                .eq(status != null, Order::getStatus, status)
                .orderByDesc(Order::getCreateTime)
                .page(page);
        return Result.success(PageResult.of(result));
    }

    // ========== 分类管理 ==========

    /**
     * 添加分类
     */
    @PostMapping("/categories")
    public Result<Void> addCategory(@RequestBody Category category) {
        checkAdmin();
        category.setDeleted(0);
        categoryService.save(category);
        return Result.success("分类添加成功", null);
    }

    /**
     * 更新分类
     */
    @PutMapping("/categories/{id}")
    public Result<Void> updateCategory(@PathVariable Long id, @RequestBody Category category) {
        checkAdmin();
        category.setId(id);
        categoryService.updateById(category);
        return Result.success("分类更新成功", null);
    }

    /**
     * 删除分类
     */
    @DeleteMapping("/categories/{id}")
    public Result<Void> deleteCategory(@PathVariable Long id) {
        checkAdmin();
        categoryService.removeById(id);
        return Result.success("分类删除成功", null);
    }

    // ========== 系统通知 ==========

    /**
     * 发送系统公告（给所有用户）
     */
    @PostMapping("/broadcast")
    public Result<Void> broadcast(@RequestParam String title, @RequestParam String content) {
        checkAdmin();
        // 获取所有用户
        userService.list().forEach(user -> {
            messageService.sendSystemMessage(user.getId(), title, content);
        });
        return Result.success("公告发送成功", null);
    }

    /**
     * 发送消息给指定用户
     */
    @PostMapping("/notify/{userId}")
    public Result<Void> notifyUser(
            @PathVariable Long userId,
            @RequestParam String title,
            @RequestParam String content) {
        checkAdmin();
        messageService.sendSystemMessage(userId, title, content);
        return Result.success("消息发送成功", null);
    }
}

