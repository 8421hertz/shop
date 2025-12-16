package com.gamemarket.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.gamemarket.common.BusinessException;
import com.gamemarket.entity.Message;
import com.gamemarket.mapper.MessageMapper;
import com.gamemarket.service.MessageService;
import org.springframework.stereotype.Service;

/**
 * 消息通知服务实现类
 */
@Service
public class MessageServiceImpl extends ServiceImpl<MessageMapper, Message> implements MessageService {

    @Override
    public void sendSystemMessage(Long userId, String title, String content) {
        sendMessage(userId, title, content, 1, null);
    }

    @Override
    public void sendOrderMessage(Long userId, String title, String content, Long orderId) {
        sendMessage(userId, title, content, 2, orderId);
    }

    @Override
    public void sendTradeMessage(Long userId, String title, String content, Long orderId) {
        sendMessage(userId, title, content, 3, orderId);
    }

    @Override
    public void sendReviewMessage(Long userId, String title, String content, Long reviewId) {
        sendMessage(userId, title, content, 4, reviewId);
    }

    private void sendMessage(Long userId, String title, String content, Integer type, Long bizId) {
        Message message = new Message();
        message.setUserId(userId);
        message.setTitle(title);
        message.setContent(content);
        message.setType(type);
        message.setBizId(bizId);
        message.setIsRead(0);
        this.save(message);
    }

    @Override
    public Page<Message> getUserMessages(Long userId, Integer type, Integer pageNum, Integer pageSize) {
        Page<Message> page = new Page<>(pageNum, pageSize);
        return this.lambdaQuery()
                .eq(Message::getUserId, userId)
                .eq(type != null, Message::getType, type)
                .orderByDesc(Message::getCreateTime)
                .page(page);
    }

    @Override
    public void markAsRead(Long userId, Long messageId) {
        Message message = this.getById(messageId);
        if (message == null || !message.getUserId().equals(userId)) {
            throw BusinessException.of("消息不存在");
        }
        message.setIsRead(1);
        this.updateById(message);
    }

    @Override
    public void markAllAsRead(Long userId) {
        this.lambdaUpdate()
                .eq(Message::getUserId, userId)
                .eq(Message::getIsRead, 0)
                .set(Message::getIsRead, 1)
                .update();
    }

    @Override
    public Long getUnreadCount(Long userId) {
        return this.lambdaQuery()
                .eq(Message::getUserId, userId)
                .eq(Message::getIsRead, 0)
                .count();
    }
}

