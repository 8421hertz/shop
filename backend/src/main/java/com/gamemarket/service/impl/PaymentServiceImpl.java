package com.gamemarket.service.impl;

import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.gamemarket.common.BusinessException;
import com.gamemarket.entity.Order;
import com.gamemarket.entity.PaymentRecord;
import com.gamemarket.entity.User;
import com.gamemarket.mapper.PaymentRecordMapper;
import com.gamemarket.service.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * 支付服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentServiceImpl extends ServiceImpl<PaymentRecordMapper, PaymentRecord> implements PaymentService {

    private final OrderService orderService;
    private final UserService userService;
    private final MessageService messageService;

    @Override
    @Transactional
    public PaymentRecord createBalancePayment(Long userId, Long orderId, BigDecimal amount) {
        // 验证订单
        Order order = orderService.getById(orderId);
        if (order == null) {
            throw BusinessException.of("订单不存在");
        }
        if (!order.getBuyerId().equals(userId)) {
            throw BusinessException.of("无权支付此订单");
        }
        if (order.getStatus() != 0) {
            throw BusinessException.of("订单状态不正确");
        }

        // 检查余额
        User user = userService.getById(userId);
        if (user.getBalance().compareTo(amount) < 0) {
            throw BusinessException.of("余额不足");
        }

        // 创建支付记录
        PaymentRecord record = new PaymentRecord();
        record.setPaymentNo(generatePaymentNo());
        record.setOrderId(orderId);
        record.setOrderNo(order.getOrderNo());
        record.setUserId(userId);
        record.setAmount(amount);
        record.setPayMethod(1); // 余额支付
        record.setStatus(1); // 直接成功
        record.setPayTime(LocalDateTime.now());
        this.save(record);

        // 扣减余额
        user.setBalance(user.getBalance().subtract(amount));
        userService.updateById(user);

        // 更新订单状态
        order.setStatus(1); // 已付款
        order.setPayTime(LocalDateTime.now());
        orderService.updateById(order);

        // 发送消息通知
        messageService.sendOrderMessage(
                order.getSellerId(),
                "订单已付款",
                "订单 " + order.getOrderNo() + " 已付款 ¥" + amount + "，请尽快发货",
                orderId
        );

        return record;
    }

    @Override
    public Map<String, Object> createAlipayPayment(Long userId, Long orderId, BigDecimal amount) {
        // 验证订单
        Order order = orderService.getById(orderId);
        if (order == null) {
            throw BusinessException.of("订单不存在");
        }
        if (!order.getBuyerId().equals(userId)) {
            throw BusinessException.of("无权支付此订单");
        }

        // 创建支付记录
        PaymentRecord record = new PaymentRecord();
        record.setPaymentNo(generatePaymentNo());
        record.setOrderId(orderId);
        record.setOrderNo(order.getOrderNo());
        record.setUserId(userId);
        record.setAmount(amount);
        record.setPayMethod(2); // 支付宝
        record.setStatus(0); // 待支付
        this.save(record);

        // 模拟返回支付宝支付参数
        Map<String, Object> result = new HashMap<>();
        result.put("paymentNo", record.getPaymentNo());
        result.put("orderNo", order.getOrderNo());
        result.put("amount", amount);
        result.put("payMethod", "alipay");
        // 模拟支付二维码URL（实际项目中应该调用支付宝SDK生成）
        result.put("qrCodeUrl", "https://example.com/pay/alipay?no=" + record.getPaymentNo());
        // 模拟支付页面URL
        result.put("payUrl", "/api/payment/mock/" + record.getPaymentNo());

        log.info("创建支付宝支付: paymentNo={}, amount={}", record.getPaymentNo(), amount);
        return result;
    }

    @Override
    public Map<String, Object> createWechatPayment(Long userId, Long orderId, BigDecimal amount) {
        // 验证订单
        Order order = orderService.getById(orderId);
        if (order == null) {
            throw BusinessException.of("订单不存在");
        }
        if (!order.getBuyerId().equals(userId)) {
            throw BusinessException.of("无权支付此订单");
        }

        // 创建支付记录
        PaymentRecord record = new PaymentRecord();
        record.setPaymentNo(generatePaymentNo());
        record.setOrderId(orderId);
        record.setOrderNo(order.getOrderNo());
        record.setUserId(userId);
        record.setAmount(amount);
        record.setPayMethod(3); // 微信
        record.setStatus(0); // 待支付
        this.save(record);

        // 模拟返回微信支付参数
        Map<String, Object> result = new HashMap<>();
        result.put("paymentNo", record.getPaymentNo());
        result.put("orderNo", order.getOrderNo());
        result.put("amount", amount);
        result.put("payMethod", "wechat");
        result.put("qrCodeUrl", "https://example.com/pay/wechat?no=" + record.getPaymentNo());
        result.put("payUrl", "/api/payment/mock/" + record.getPaymentNo());

        log.info("创建微信支付: paymentNo={}, amount={}", record.getPaymentNo(), amount);
        return result;
    }

    @Override
    @Transactional
    public void handlePaymentCallback(String paymentNo, boolean success) {
        PaymentRecord record = this.lambdaQuery()
                .eq(PaymentRecord::getPaymentNo, paymentNo)
                .one();

        if (record == null) {
            throw BusinessException.of("支付记录不存在");
        }

        if (record.getStatus() != 0) {
            log.warn("支付状态已更新，忽略回调: paymentNo={}", paymentNo);
            return;
        }

        if (success) {
            // 支付成功
            record.setStatus(1);
            record.setPayTime(LocalDateTime.now());
            record.setThirdPartyNo("MOCK_" + IdUtil.fastSimpleUUID().substring(0, 16).toUpperCase());
            this.updateById(record);

            // 更新订单状态
            Order order = orderService.getById(record.getOrderId());
            order.setStatus(1); // 已付款
            order.setPayTime(LocalDateTime.now());
            orderService.updateById(order);

            // 发送消息通知
            messageService.sendOrderMessage(
                    order.getSellerId(),
                    "订单已付款",
                    "订单 " + order.getOrderNo() + " 已付款 ¥" + record.getAmount() + "，请尽快发货",
                    order.getId()
            );
            messageService.sendOrderMessage(
                    order.getBuyerId(),
                    "支付成功",
                    "订单 " + order.getOrderNo() + " 支付成功",
                    order.getId()
            );

            log.info("支付成功: paymentNo={}, orderId={}", paymentNo, record.getOrderId());
        } else {
            // 支付失败
            record.setStatus(2);
            this.updateById(record);
            log.info("支付失败: paymentNo={}", paymentNo);
        }
    }

    @Override
    public PaymentRecord getPaymentStatus(String paymentNo) {
        return this.lambdaQuery()
                .eq(PaymentRecord::getPaymentNo, paymentNo)
                .one();
    }

    @Override
    @Transactional
    public void refund(Long orderId) {
        // 查找支付记录
        PaymentRecord record = this.lambdaQuery()
                .eq(PaymentRecord::getOrderId, orderId)
                .eq(PaymentRecord::getStatus, 1)
                .one();

        if (record == null) {
            throw BusinessException.of("未找到有效的支付记录");
        }

        // 更新支付记录状态
        record.setStatus(3); // 已退款
        this.updateById(record);

        // 如果是余额支付，退回余额
        if (record.getPayMethod() == 1) {
            User user = userService.getById(record.getUserId());
            user.setBalance(user.getBalance().add(record.getAmount()));
            userService.updateById(user);
        }

        // 发送消息通知
        messageService.sendTradeMessage(
                record.getUserId(),
                "退款成功",
                "订单 " + record.getOrderNo() + " 已退款 ¥" + record.getAmount(),
                orderId
        );

        log.info("退款成功: orderId={}, amount={}", orderId, record.getAmount());
    }

    private String generatePaymentNo() {
        return "PAY" + System.currentTimeMillis() + IdUtil.fastSimpleUUID().substring(0, 6).toUpperCase();
    }
}

