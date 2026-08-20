package com.example.mall.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public final class TradeRequests {
    private TradeRequests() { }
    public record CartSave(@NotNull Long productId, @NotNull @Min(1) Integer quantity) { }
    public record CartUpdate(@NotNull @Min(1) Integer quantity) { }
    public record OrderCreate(@NotNull Long addressId, @NotNull Long productId, @NotNull @Min(1) Integer quantity, String remark) { }
    public record CartOrderCreate(@NotNull Long addressId, String remark) { }
    public record AfterSaleCreate(@NotNull Long orderId, @NotNull String type, @NotNull String reason) { }
}