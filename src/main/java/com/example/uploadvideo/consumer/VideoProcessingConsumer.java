package com.example.uploadvideo.consumer;

import cn.hutool.json.JSONUtil;
import com.example.uploadvideo.config.RocketMQConstants;
import com.example.uploadvideo.dto.VideoProcessingMessage;
import com.example.uploadvideo.entity.VideoInfo;
import com.example.uploadvideo.repository.VideoInfoRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * 视频处理消费者
 */
@Slf4j
@Component
@RequiredArgsConstructor
@RocketMQMessageListener(
        topic = RocketMQConstants.VIDEO_PROCESSING_TOPIC,
        consumerGroup = RocketMQConstants.VIDEO_PROCESSING_CONSUMER_GROUP,
        selectorExpression = RocketMQConstants.VIDEO_PROCESSING_TAG,
        nameServer = "${spring.rocketmq.name-server}"
)
public class VideoProcessingConsumer implements RocketMQListener<String> {

    private final VideoInfoRepository videoInfoRepository;

    /**
     * 监听视频处理消息
     */
    @Override
    public void onMessage(String message) {
        try {
            VideoProcessingMessage msg = JSONUtil.toBean(message, VideoProcessingMessage.class);
            log.info("收到视频处理消息, videoId: {}", msg.getVideoId());

            // 1. 解析视频元信息(时长、分辨率、帧率等)
            parseVideoMetadata(msg);

            // 2. 截取封面图
            generateCoverImage(msg);

            // 3. 多清晰度转码(1080P/720P/480P/360P)
            transcodeVideo(msg);

            // 4. 添加水印(可选)
            addWatermark(msg);

            // 5. 内容安全审核
            auditVideo(msg);

            // 6. 更新视频状态为正常
            updateVideoStatus(msg.getVideoId(), 2); // 2-正常

            log.info("视频处理完成, videoId: {}", msg.getVideoId());

        } catch (Exception e) {
            log.error("视频处理失败", e);
            // 处理失败,更新状态
            try {
                updateVideoStatus(getVideoIdFromMessage(message), 3); // 3-封禁
            } catch (Exception ex) {
                log.error("更新视频状态失败", ex);
            }
        }
    }

    /**
     * 解析视频元信息
     */
    private void parseVideoMetadata(VideoProcessingMessage msg) {
        log.info("解析视频元信息, videoId: {}", msg.getVideoId());
        // TODO: 调用云厂商媒体处理服务解析元信息
        // 实际项目中应该使用云厂商的媒体处理API
        
        VideoInfo videoInfo = videoInfoRepository.findById(msg.getVideoId()).orElse(null);
        if (videoInfo != null) {
            // 模拟设置视频信息
            videoInfo.setDuration(120); // 时长120秒
            videoInfo.setResolution("1920x1080");
            videoInfoRepository.save(videoInfo);
        }
    }

    /**
     * 生成封面图
     */
    private void generateCoverImage(VideoProcessingMessage msg) {
        log.info("生成封面图, videoId: {}", msg.getVideoId());
        // TODO: 调用云厂商截图服务
        // 截取第2秒、中间帧、关键帧三张封面
        
        VideoInfo videoInfo = videoInfoRepository.findById(msg.getVideoId()).orElse(null);
        if (videoInfo != null) {
            // 模拟设置封面URL
            videoInfo.setCoverUrl("https://cdn.yourdomain.com/cover/" + msg.getMd5() + ".jpg");
            videoInfoRepository.save(videoInfo);
        }
    }

    /**
     * 视频转码
     */
    private void transcodeVideo(VideoProcessingMessage msg) {
        log.info("视频转码, videoId: {}", msg.getVideoId());
        // TODO: 调用云厂商转码服务
        // 生成1080P/720P/480P/360P多个清晰度
        // 生成HLS(m3u8)格式
        
        VideoInfo videoInfo = videoInfoRepository.findById(msg.getVideoId()).orElse(null);
        if (videoInfo != null) {
            // 模拟设置CDN地址
            videoInfo.setCdnUrl("https://cdn.yourdomain.com/" + msg.getOssKey());
            videoInfoRepository.save(videoInfo);
        }
    }

    /**
     * 添加水印
     */
    private void addWatermark(VideoProcessingMessage msg) {
        log.info("添加水印, videoId: {}", msg.getVideoId());
        // TODO: 调用云厂商水印服务
    }

    /**
     * 内容审核
     */
    private void auditVideo(VideoProcessingMessage msg) {
        log.info("内容审核, videoId: {}", msg.getVideoId());
        // TODO: 调用云厂商内容审核服务
        // 画面审核、音频审核、文本审核、违规识别
    }

    /**
     * 更新视频状态
     */
    private void updateVideoStatus(Long videoId, Integer status) {
        VideoInfo videoInfo = videoInfoRepository.findById(videoId).orElse(null);
        if (videoInfo != null) {
            videoInfo.setStatus(status);
            videoInfoRepository.save(videoInfo);
            log.info("更新视频状态成功, videoId: {}, status: {}", videoId, status);
        }
    }

    /**
     * 从消息中提取视频ID
     */
    private Long getVideoIdFromMessage(String message) {
        try {
            VideoProcessingMessage msg = JSONUtil.toBean(message, VideoProcessingMessage.class);
            return msg.getVideoId();
        } catch (Exception e) {
            log.error("解析消息失败", e);
            return null;
        }
    }
}
