package com.example.mall.controller;

import com.example.mall.common.Result;
import com.example.mall.dto.AddressRequests;
import com.example.mall.dto.ProfileRequests;
import com.example.mall.entity.User;
import com.example.mall.entity.UserAddress;
import com.example.mall.security.RequireRole;
import com.example.mall.security.UserContext;
import com.example.mall.service.UserService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/users")
@RequireRole({"BUYER", "SELLER", "ADMIN"})
public class UserController {
    private final UserService userService;
    public UserController(UserService userService) { this.userService = userService; }
    @GetMapping("/me") public Result<User> me() { return Result.success(userService.current(UserContext.userId())); }
    @PutMapping("/me") public Result<com.example.mall.vo.UserView> update(@Valid @RequestBody ProfileRequests.Update request) { return Result.success(userService.updateProfile(UserContext.userId(), request)); }
    @GetMapping("/addresses") public Result<List<UserAddress>> addresses() { return Result.success(userService.addresses(UserContext.userId())); }
    @PostMapping("/addresses") public Result<UserAddress> saveAddress(@RequestParam(required = false) Long id, @Valid @RequestBody AddressRequests.Save request) { return Result.success(userService.saveAddress(UserContext.userId(), id, request)); }
    @DeleteMapping("/addresses/{id}") public Result<Void> deleteAddress(@PathVariable Long id) { userService.deleteAddress(UserContext.userId(), id); return Result.success(); }
}
