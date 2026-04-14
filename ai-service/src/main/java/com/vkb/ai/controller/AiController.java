package com.vkb.ai.controller;

import com.vkb.ai.dto.AnalyzeResultDTO;
import com.vkb.ai.dto.ChatRequest;
import com.vkb.ai.service.AiService;
import com.vkb.common.util.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/ai")
@RequiredArgsConstructor
@Tag(name = "AI 接口")
public class AiController {

    private final AiService aiService;

    @PostMapping("/analyze/{videoId}")
    @Operation(summary = "触发视频 AI 分析")
    public Result<Long> triggerAnalysis(@PathVariable Long videoId,
                                        @RequestHeader("X-User-Id") Long userId,
                                        @RequestParam String videoUrl) {
        return Result.success(aiService.triggerAnalysis(videoId, userId, videoUrl));
    }

    @GetMapping("/progress/{taskId}")
    @Operation(summary = "获取分析进度")
    public Result<String> getProgress(@PathVariable Long taskId) {
        return Result.success(aiService.getAnalysisProgress(taskId));
    }

    @GetMapping("/result/{videoId}")
    @Operation(summary = "获取分析结果")
    public Result<AnalyzeResultDTO> getResult(@PathVariable Long videoId) {
        return Result.success(aiService.getAnalysisResult(videoId));
    }

    @PostMapping("/chat")
    @Operation(summary = "AI 问答")
    public Result<String> chat(@Valid @RequestBody ChatRequest request,
                                @RequestHeader("X-User-Id") Long userId) {
        return Result.success(aiService.chat(request));
    }

    @PostMapping("/mindmap/{videoId}")
    @Operation(summary = "生成思维导图")
    public Result<AnalyzeResultDTO.MindmapDTO> generateMindmap(@PathVariable Long videoId) {
        return Result.success(aiService.generateMindmap(videoId));
    }
}
