package com.vkb.video.mq;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class VideoMessageProducer {

    private final RabbitTemplate rabbitTemplate;

    public static final String EXCHANGE_NAME = "video.exchange";
    public static final String ROUTING_KEY_ANALYZE = "video.analyze";

    /**
     * 发送视频分析消息
     */
    public void sendAnalyzeMessage(Long videoId, Long userId, String videoUrl) {
        String message = String.format("{\"videoId\":%d,\"userId\":%d,\"videoUrl\":\"%s\"}", videoId, userId, videoUrl);
        rabbitTemplate.convertAndSend(EXCHANGE_NAME, ROUTING_KEY_ANALYZE, message);
        log.info("发送视频分析消息: videoId={}", videoId);
    }
}
