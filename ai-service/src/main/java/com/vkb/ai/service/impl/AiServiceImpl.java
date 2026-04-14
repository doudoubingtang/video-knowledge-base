package com.vkb.ai.service.impl;

import cn.hutool.json.JSONUtil;
import com.vkb.ai.dto.AnalyzeResultDTO;
import com.vkb.ai.dto.ChatRequest;
import com.vkb.ai.entity.AiAnalysisTask;
import com.vkb.ai.mapper.AiAnalysisTaskMapper;
import com.vkb.ai.service.AiService;
import com.vkb.common.exception.BizException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class AiServiceImpl implements AiService {

    private final AiAnalysisTaskMapper taskMapper;
    private final RedisTemplate<String, Object> redisTemplate;

    @Value("${spring.ai.openai.api-key}")
    private String openAiApiKey;

    private static final String PROGRESS_PREFIX = "ai:progress:";
    private static final String RESULT_PREFIX = "ai:result:";

    @Override
    public Long triggerAnalysis(Long videoId, Long userId, String videoUrl) {
        // 创建分析任务
        AiAnalysisTask task = new AiAnalysisTask();
        task.setVideoId(videoId);
        task.setUserId(userId);
        task.setTaskType(1); // 全量分析
        task.setStatus(0); // 进行中
        task.setProgress("0");
        taskMapper.insert(task);

        // 存储任务 ID 到 Redis 用于进度追踪
        redisTemplate.opsForValue().set(PROGRESS_PREFIX + task.getId(), "0", 24, java.util.concurrent.TimeUnit.HOURS);

        log.info("创建 AI 分析任务: taskId={}, videoId={}", task.getId(), videoId);

        // TODO: 实际发送消息到 RabbitMQ 触发异步分析
        // messageProducer.sendAnalyzeTask(task.getId(), videoUrl);

        return task.getId();
    }

    @Override
    public String getAnalysisProgress(Long taskId) {
        Object progress = redisTemplate.opsForValue().get(PROGRESS_PREFIX + taskId);
        return progress != null ? progress.toString() : "0";
    }

    @Override
    public AnalyzeResultDTO getAnalysisResult(Long videoId) {
        Object cached = redisTemplate.opsForValue().get(RESULT_PREFIX + videoId);
        if (cached != null) {
            String json = cached.toString();
            return JSONUtil.toBean(json, AnalyzeResultDTO.class);
        }

        // TODO: 从数据库查询并构建结果
        throw BizException.notFound("分析结果不存在");
    }

    @Override
    public String chat(ChatRequest request) {
        // TODO: 实现 RAG 问答
        // 1. 获取视频相关文本
        // 2. 向量检索
        // 3. 构建 Prompt
        // 4. 调用 LLM

        log.info("AI 问答: videoId={}, question={}", request.getVideoId(), request.getQuestion());

        return "这是一个模拟的 AI 回答。在实际实现中，这里会调用 LLM API 结合 RAG 技术生成答案。";
    }

    @Override
    public AnalyzeResultDTO.MindmapDTO generateMindmap(Long videoId) {
        // TODO: 实现思维导图生成
        // 1. 获取视频摘要文本
        // 2. 调用 LLM 生成思维导图结构
        // 3. 返回 JSON 格式的思维导图

        log.info("生成思维导图: videoId={}", videoId);

        // 返回示例结构
        return AnalyzeResultDTO.MindmapDTO.builder()
                .root("视频主题")
                .children(java.util.List.of(
                        AnalyzeResultDTO.MindmapNode.builder()
                                .topic("章节一：基础知识")
                                .children(java.util.List.of(
                                        AnalyzeResultDTO.MindmapNode.builder().topic("要点1.1").build(),
                                        AnalyzeResultDTO.MindmapNode.builder().topic("要点1.2").build()
                                ))
                                .build(),
                        AnalyzeResultDTO.MindmapNode.builder()
                                .topic("章节二：进阶内容")
                                .children(java.util.List.of(
                                        AnalyzeResultDTO.MindmapNode.builder().topic("要点2.1").build(),
                                        AnalyzeResultDTO.MindmapNode.builder().topic("要点2.2").build()
                                ))
                                .build()
                ))
                .build();
    }
}
