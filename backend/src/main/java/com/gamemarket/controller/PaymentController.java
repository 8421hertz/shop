package com.gamemarket.controller;

import com.gamemarket.common.Result;
import com.gamemarket.entity.Order;
import com.gamemarket.entity.PaymentRecord;
import com.gamemarket.service.OrderService;
import com.gamemarket.service.PaymentService;
import com.gamemarket.util.UserContext;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 支付控制器
 */
@RestController
@RequestMapping("/payment")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;
    private final OrderService orderService;

    /**
     * 余额支付
     */
    @PostMapping("/balance/{orderId}")
    public Result<PaymentRecord> balancePay(@PathVariable Long orderId) {
        Long userId = UserContext.getUserId();
        Order order = orderService.getById(orderId);
        PaymentRecord record = paymentService.createBalancePayment(userId, orderId, order.getTotalAmount());
        return Result.success("支付成功", record);
    }

    /**
     * 创建支付宝支付
     */
    @PostMapping("/alipay/{orderId}")
    public Result<Map<String, Object>> createAlipay(@PathVariable Long orderId) {
        Long userId = UserContext.getUserId();
        Order order = orderService.getById(orderId);
        Map<String, Object> result = paymentService.createAlipayPayment(userId, orderId, order.getTotalAmount());
        return Result.success("创建支付成功", result);
    }

    /**
     * 创建微信支付
     */
    @PostMapping("/wechat/{orderId}")
    public Result<Map<String, Object>> createWechat(@PathVariable Long orderId) {
        Long userId = UserContext.getUserId();
        Order order = orderService.getById(orderId);
        Map<String, Object> result = paymentService.createWechatPayment(userId, orderId, order.getTotalAmount());
        return Result.success("创建支付成功", result);
    }

    /**
     * 模拟支付成功回调（测试用）
     */
    @PostMapping("/mock/{paymentNo}/success")
    public Result<Void> mockPaySuccess(@PathVariable String paymentNo) {
        paymentService.handlePaymentCallback(paymentNo, true);
        return Result.success("支付成功", null);
    }

    /**
     * 模拟支付失败回调（测试用）
     */
    @PostMapping("/mock/{paymentNo}/fail")
    public Result<Void> mockPayFail(@PathVariable String paymentNo) {
        paymentService.handlePaymentCallback(paymentNo, false);
        return Result.success("支付失败", null);
    }

    /**
     * 查询支付状态
     */
    @GetMapping("/status/{paymentNo}")
    public Result<PaymentRecord> getPaymentStatus(@PathVariable String paymentNo) {
        PaymentRecord record = paymentService.getPaymentStatus(paymentNo);
        return Result.success(record);
    }
}

