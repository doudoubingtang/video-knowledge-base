package com.vkb.ai.service;

import com.vkb.ai.dto.AnalyzeResultDTO;
import com.vkb.ai.dto.ChatRequest;

public interface AiService {

    /**
     * 触发视频 AI 分析
     */
    Long triggerAnalysis(Long videoId, Long userId, String videoUrl);

    /**
     * 获取分析进度
     */
    String getAnalysisProgress(Long taskId);

    /**
     * 获取分析结果
     */
    AnalyzeResultDTO getAnalysisResult(Long videoId);

    /**
     * AI 问答
     */
    String chat(ChatRequest request);

    /**
     * 生成思维导图
     */
    AnalyzeResultDTO.MindmapDTO generateMindmap(Long videoId);
}
