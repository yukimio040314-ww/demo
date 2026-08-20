package com.example.mall.controller;

import com.example.mall.common.Result;
import com.example.mall.dto.TradeRequests;
import com.example.mall.entity.TradeOrder;
import com.example.mall.security.RequireRole;
import com.example.mall.security.UserContext;
import com.example.mall.service.OrderService;
import com.example.mall.vo.OrderView;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/orders")
@RequireRole({"BUYER", "SELLER", "ADMIN"})
public class OrderController {
    private final OrderService orderService;
    public OrderController(OrderService orderService) { this.orderService = orderService; }
    @PostMapping public Result<TradeOrder> create(@Valid @RequestBody TradeRequests.OrderCreate request) { return Result.success(orderService.create(UserContext.userId(), request)); }
    @PostMapping("/from-cart") public Result<TradeOrder> createFromCart(@Valid @RequestBody TradeRequests.CartOrderCreate request) { return Result.success(orderService.createFromCart(UserContext.userId(), request)); }
    @GetMapping public Result<List<TradeOrder>> list() { return Result.success(orderService.list(UserContext.userId())); }
    @GetMapping("/{id}") public Result<OrderView> detail(@PathVariable Long id) { return Result.success(orderService.detail(UserContext.userId(), id)); }
    @PostMapping("/{id}/cancel") public Result<Void> cancel(@PathVariable Long id) { orderService.cancel(UserContext.userId(), id); return Result.success(); }
    @PostMapping("/{id}/confirm") public Result<Void> confirm(@PathVariable Long id) { orderService.confirm(UserContext.userId(), id); return Result.success(); }
}