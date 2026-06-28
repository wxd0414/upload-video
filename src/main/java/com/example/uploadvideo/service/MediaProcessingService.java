package com.example.uploadvideo.service;

import cn.hutool.json.JSONUtil;
import com.example.uploadvideo.config.RocketMQConstants;
import com.example.uploadvideo.dto.VideoProcessingMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Service;

/**
 * 媒体处理消息服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MediaProcessingService {

    private final RocketMQTemplate rocketMQTemplate;

    /**
     * 发送视频处理消息
     *
     * @param message 消息内容
     */
    public void sendProcessingMessage(VideoProcessingMessage message) {
        try {
            message.setCreateTime(System.currentTimeMillis());
            
            // 使用RocketMQ发送消息
            rocketMQTemplate.syncSend(
                    RocketMQConstants.VIDEO_PROCESSING_TOPIC + ":" + RocketMQConstants.VIDEO_PROCESSING_TAG,
                    MessageBuilder.withPayload(JSONUtil.toJsonStr(message)).build()
            );
            
            log.info("发送视频处理消息成功, videoId: {}", message.getVideoId());
        } catch (Exception e) {
            log.error("发送视频处理消息失败", e);
            throw new RuntimeException("发送视频处理消息失败", e);
        }
    }
}
