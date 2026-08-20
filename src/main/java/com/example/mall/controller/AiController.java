package com.example.mall.controller;

import com.example.mall.common.Result;
import com.example.mall.dto.AiRequest;
import com.example.mall.security.RequireRole;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/ai")
@RequireRole({"BUYER", "SELLER", "ADMIN"})
public class AiController {
    @PostMapping("/chat")
    public Result<Map<String, String>> chat(@Valid @RequestBody AiRequest request) {
        return Result.success(Map.of("conversationId", request.conversationId(), "reply", "AI 助手基础接口已就绪，请配置 DEEPSEEK_API_KEY 后启用模型对话。"));
    }
}
