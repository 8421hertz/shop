package com.gamemarket.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.gamemarket.entity.Message;

/**
 * 消息通知服务接口
 */
public interface MessageService extends IService<Message> {

    /**
     * 发送系统通知
     */
    void sendSystemMessage(Long userId, String title, String content);

    /**
     * 发送订单消息
     */
    void sendOrderMessage(Long userId, String title, String content, Long orderId);

    /**
     * 发送交易消息
     */
    void sendTradeMessage(Long userId, String title, String content, Long orderId);

    /**
     * 发送评价消息
     */
    void sendReviewMessage(Long userId, String title, String content, Long reviewId);

    /**
     * 获取用户消息列表
     */
    Page<Message> getUserMessages(Long userId, Integer type, Integer pageNum, Integer pageSize);

    /**
     * 标记消息为已读
     */
    void markAsRead(Long userId, Long messageId);

    /**
     * 标记所有消息为已读
     */
    void markAllAsRead(Long userId);

    /**
     * 获取未读消息数量
     */
    Long getUnreadCount(Long userId);
}

