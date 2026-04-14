package com.vkb.ai.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ChatRequest {

    private Long videoId;

    @NotBlank(message = "问题不能为空")
    private String question;

    private String conversationId;
}
