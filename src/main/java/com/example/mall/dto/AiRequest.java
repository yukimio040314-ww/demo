package com.example.mall.dto;

import jakarta.validation.constraints.NotBlank;

public record AiRequest(@NotBlank String conversationId, @NotBlank String message) { }
