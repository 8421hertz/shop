package com.gamemarket.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.gamemarket.common.PageResult;
import com.gamemarket.common.Result;
import com.gamemarket.entity.Message;
import com.gamemarket.service.MessageService;
import com.gamemarket.util.UserContext;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 消息通知控制器
 */
@RestController
@RequestMapping("/message")
@RequiredArgsConstructor
public class MessageController {

    private final MessageService messageService;

    /**
     * 获取消息列表
     */
    @GetMapping("/list")
    public Result<PageResult<Message>> getMessages(
            @RequestParam(required = false) Integer type,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        Long userId = UserContext.getUserId();
        Page<Message> page = messageService.getUserMessages(userId, type, pageNum, pageSize);
        return Result.success(PageResult.of(page));
    }

    /**
     * 获取未读消息数量
     */
    @GetMapping("/unread-count")
    public Result<Long> getUnreadCount() {
        Long userId = UserContext.getUserId();
        Long count = messageService.getUnreadCount(userId);
        return Result.success(count);
    }

    /**
     * 标记消息为已读
     */
    @PostMapping("/read/{id}")
    public Result<Void> markAsRead(@PathVariable Long id) {
        Long userId = UserContext.getUserId();
        messageService.markAsRead(userId, id);
        return Result.success();
    }

    /**
     * 标记所有消息为已读
     */
    @PostMapping("/read-all")
    public Result<Void> markAllAsRead() {
        Long userId = UserContext.getUserId();
        messageService.markAllAsRead(userId);
        return Result.success("全部标记为已读", null);
    }
}

