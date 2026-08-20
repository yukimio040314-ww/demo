package com.example.mall.controller;

import com.example.mall.common.PageResult;
import com.example.mall.common.Result;
import com.example.mall.dto.ProductRequests;
import com.example.mall.entity.Product;
import com.example.mall.security.RequireRole;
import com.example.mall.security.UserContext;
import com.example.mall.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/products")
public class ProductController {
    private final ProductService productService;
    public ProductController(ProductService productService) { this.productService = productService; }
    @GetMapping public Result<PageResult<Product>> page(ProductRequests.Query query) { return Result.success(productService.page(query)); }
    @GetMapping("/{id}") public Result<Product> detail(@PathVariable Long id) { return Result.success(productService.detail(id)); }
    @GetMapping("/seller/mine") @RequireRole({"SELLER", "ADMIN"}) public Result<List<Product>> mine() { return Result.success(productService.sellerProducts(UserContext.userId())); }
    @PostMapping @RequireRole({"SELLER", "ADMIN"}) public Result<Product> save(@RequestParam(required = false) Long id, @Valid @RequestBody ProductRequests.Save request) { return Result.success(productService.save(UserContext.userId(), id, request)); }
    @PutMapping("/{id}/status") @RequireRole({"SELLER", "ADMIN"}) public Result<Void> status(@PathVariable Long id, @RequestParam int value) { productService.changeStatus(UserContext.userId(), id, value); return Result.success(); }
    @DeleteMapping("/{id}") @RequireRole({"SELLER", "ADMIN"}) public Result<Void> delete(@PathVariable Long id) { productService.delete(UserContext.userId(), id); return Result.success(); }
}
