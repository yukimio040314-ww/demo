package com.example.mall.controller;

import com.example.mall.common.BusinessException;
import com.example.mall.common.Result;
import com.example.mall.entity.TradeOrder;
import com.example.mall.security.RequireRole;
import com.example.mall.security.UserContext;
import com.example.mall.service.OrderService;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {
    private final OrderService orderService;
    public PaymentController(OrderService orderService) { this.orderService = orderService; }
    @PostMapping("/{orderNo}/mock") @RequireRole({"BUYER", "SELLER", "ADMIN"}) public Result<Map<String, String>> mockPay(@PathVariable String orderNo) { TradeOrder order = orderService.byOrderNo(orderNo); if (order == null || !order.getUserId().equals(UserContext.userId())) throw new BusinessException(403, "无权支付该订单"); orderService.pay(orderNo); return Result.success(Map.of("status", "PAID")); }
    @PostMapping("/callback") public Result<Void> callback(@RequestParam String orderNo, @RequestParam String status) { if ("SUCCESS".equalsIgnoreCase(status)) orderService.pay(orderNo); return Result.success(); }
}
