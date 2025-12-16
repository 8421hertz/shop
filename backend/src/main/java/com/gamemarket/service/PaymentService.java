package com.gamemarket.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.gamemarket.entity.PaymentRecord;

import java.math.BigDecimal;
import java.util.Map;

/**
 * 支付服务接口
 */
public interface PaymentService extends IService<PaymentRecord> {

    /**
     * 创建支付（余额支付）
     */
    PaymentRecord createBalancePayment(Long userId, Long orderId, BigDecimal amount);

    /**
     * 模拟创建第三方支付（支付宝）
     */
    Map<String, Object> createAlipayPayment(Long userId, Long orderId, BigDecimal amount);

    /**
     * 模拟创建第三方支付（微信）
     */
    Map<String, Object> createWechatPayment(Long userId, Long orderId, BigDecimal amount);

    /**
     * 模拟支付回调
     */
    void handlePaymentCallback(String paymentNo, boolean success);

    /**
     * 查询支付状态
     */
    PaymentRecord getPaymentStatus(String paymentNo);

    /**
     * 退款
     */
    void refund(Long orderId);
}

