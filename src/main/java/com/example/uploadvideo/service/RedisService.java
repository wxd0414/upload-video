package com.example.uploadvideo.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.Set;
import java.util.concurrent.TimeUnit;

/**
 * Redis服务 - 用于限流、分片记录、秒传等
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RedisService {

    private final RedisTemplate<String, Object> redisTemplate;

    private static final String RATE_LIMIT_KEY = "rate_limit:";
    private static final String CHUNK_UPLOAD_KEY = "chunk_upload:";
    private static final String VIDEO_MD5_KEY = "video_md5:";
    private static final String UPLOAD_OSS_KEY = "upload_oss_key:";

    /**
     * 限流检查
     *
     * @param key 限流Key(用户ID或IP)
     * @param limitTime 限制时间窗口(分钟)
     * @param maxCount 最大请求次数
     * @return 是否允许请求
     */
    public boolean checkRateLimit(String key, long limitTime, int maxCount) {
        String rateLimitKey = RATE_LIMIT_KEY + key;
        
        // 获取当前计数
        Long count = redisTemplate.opsForValue().getOperations().opsForValue().increment(rateLimitKey, 1);
        
        if (count != null && count == 1) {
            // 第一次请求,设置过期时间
            redisTemplate.expire(rateLimitKey, limitTime, TimeUnit.MINUTES);
        }
        
        if (count != null && count > maxCount) {
            log.warn("限流触发, key: {}, count: {}", key, count);
            return false;
        }
        
        return true;
    }

    /**
     * 保存分片上传状态
     *
     * @param md5 文件MD5
     * @param chunkIndex 分片索引
     * @param expireHours 过期时间(小时)
     */
    public void saveChunkStatus(String md5, int chunkIndex, long expireHours) {
        String key = CHUNK_UPLOAD_KEY + md5;
        redisTemplate.opsForSet().add(key, chunkIndex);
        redisTemplate.expire(key, expireHours, TimeUnit.HOURS);
    }

    /**
     * 获取已上传的分片集合
     *
     * @param md5 文件MD5
     * @return 已上传分片索引集合
     */
    public Set<Object> getUploadedChunks(String md5) {
        String key = CHUNK_UPLOAD_KEY + md5;
        return redisTemplate.opsForSet().members(key);
    }

    /**
     * 删除分片上传记录
     *
     * @param md5 文件MD5
     */
    public void deleteChunkRecord(String md5) {
        String key = CHUNK_UPLOAD_KEY + md5;
        redisTemplate.delete(key);
    }

    /**
     * 检查是否秒传(MD5是否存在)
     *
     * @param md5 文件MD5
     * @return 视频ID,不存在返回null
     */
    public Long checkQuickUpload(String md5) {
        String key = VIDEO_MD5_KEY + md5;
        Object videoId = redisTemplate.opsForValue().get(key);
        return videoId != null ? Long.valueOf(videoId.toString()) : null;
    }

    /**
     * 保存MD5映射(用于秒传)
     *
     * @param md5 文件MD5
     * @param videoId 视频ID
     * @param expireDays 过期天数
     */
    public void saveMd5Mapping(String md5, Long videoId, long expireDays) {
        String key = VIDEO_MD5_KEY + md5;
        redisTemplate.opsForValue().set(key, videoId, expireDays, TimeUnit.DAYS);
    }

    /**
     * 删除MD5映射
     *
     * @param md5 文件MD5
     */
    public void deleteMd5Mapping(String md5) {
        String key = VIDEO_MD5_KEY + md5;
        redisTemplate.delete(key);
    }

    /**
     * 获取每日上传次数
     *
     * @param userId 用户ID
     * @return 上传次数
     */
    public Long getDailyUploadCount(Long userId) {
        String key = "daily_upload:" + userId + ":" + java.time.LocalDate.now();
        Object count = redisTemplate.opsForValue().get(key);
        return count != null ? Long.valueOf(count.toString()) : 0L;
    }

    /**
     * 增加每日上传次数
     *
     * @param userId 用户ID
     */
    public void incrementDailyUploadCount(Long userId) {
        String key = "daily_upload:" + userId + ":" + java.time.LocalDate.now();
        redisTemplate.opsForValue().increment(key, 1);
        redisTemplate.expire(key, 1, TimeUnit.DAYS);
    }

    /**
     * 保存OSS Key(用于完成上传时验证)
     *
     * @param key Redis Key
     * @param ossKey OSS存储路径
     * @param expireSeconds 过期时间(秒)
     */
    public void saveOssKey(String key, String ossKey, long expireSeconds) {
        redisTemplate.opsForValue().set(key, ossKey, expireSeconds, TimeUnit.SECONDS);
    }

    /**
     * 获取OSS Key
     *
     * @param key Redis Key
     * @return OSS存储路径
     */
    public String getOssKey(String key) {
        Object value = redisTemplate.opsForValue().get(key);
        return value != null ? value.toString() : null;
    }

    /**
     * 删除OSS Key
     *
     * @param key Redis Key
     */
    public void deleteOssKey(String key) {
        redisTemplate.delete(key);
    }
}
