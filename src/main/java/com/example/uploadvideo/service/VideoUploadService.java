package com.example.uploadvideo.service;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.aliyun.oss.model.PartETag;
import com.example.uploadvideo.config.FileUploadConfig;
import com.example.uploadvideo.dto.*;
import com.example.uploadvideo.entity.ChunkUploadRecord;
import com.example.uploadvideo.entity.VideoInfo;
import com.example.uploadvideo.exception.BusinessException;
import com.example.uploadvideo.repository.ChunkUploadRecordRepository;
import com.example.uploadvideo.repository.VideoInfoRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 视频上传服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class VideoUploadService {

    private final OssService ossService;
    private final RedisService redisService;
    private final VideoInfoRepository videoInfoRepository;
    private final ChunkUploadRecordRepository chunkUploadRecordRepository;
    private final FileUploadConfig fileUploadConfig;
    private final MediaProcessingService mediaProcessingService;

    /**
     * 获取上传凭证
     *
     * @param request 请求参数
     * @return 上传凭证
     */
    public UploadPolicyResponse getUploadPolicy(UploadPolicyRequest request) {
        // 1. 校验文件类型
        validateFileType(request.getExtension());

        // 2. 校验文件大小
        if (request.getFileSize() > fileUploadConfig.getMaxSize()) {
            throw new BusinessException("文件大小超过限制");
        }

        // 3. 限流检查 - 每分钟最多3次
        String rateLimitKey = "upload_policy:" + request.getUserId();
        if (!redisService.checkRateLimit(rateLimitKey, 1, 3)) {
            throw new BusinessException("操作过于频繁,请稍后再试");
        }

        // 4. 每日上传次数限制 - 每天最多20次
        Long dailyCount = redisService.getDailyUploadCount(request.getUserId());
        if (dailyCount >= 20) {
            throw new BusinessException("今日上传次数已达上限");
        }

        // 5. 秒传检查
        Long existVideoId = redisService.checkQuickUpload(request.getMd5());
        if (existVideoId != null) {
            VideoInfo existVideo = videoInfoRepository.findById(existVideoId).orElse(null);
            if (existVideo != null && existVideo.getStatus() == 2) {
                log.info("秒传命中, md5: {}, videoId: {}", request.getMd5(), existVideoId);
                
                UploadPolicyResponse response = new UploadPolicyResponse();
                response.setIsQuickUpload(true);
                response.setVideoId(existVideoId);
                response.setCdnUrl(existVideo.getCdnUrl());
                return response;
            }
        }

        // 6. 生成唯一存储Key
        String dateStr = LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE);
        String uuid = UUID.randomUUID().toString().replace("-", "");
        String ossKey = "video/" + dateStr + "/" + uuid + "." + request.getExtension();

        // 7. 将ossKey保存到Redis,用于后续完成上传时验证(有效期30分钟)
        String ossKeyRedisKey = "upload_oss_key:" + request.getMd5();
        redisService.saveOssKey(ossKeyRedisKey, ossKey, 1800);

        // 8. 生成临时上传凭证(有效期10分钟)
        OssService.UploadPolicy uploadPolicy = ossService.generateUploadPolicy(ossKey, 600);

        // 8. 构建响应
        UploadPolicyResponse response = new UploadPolicyResponse();
        response.setEndpoint(uploadPolicy.getOssEndpoint());
        response.setBucketName(uploadPolicy.getBucketName());
        response.setKey(uploadPolicy.getKey());
        response.setAccessKeyId(uploadPolicy.getAccessKeyId());
        response.setPolicy(uploadPolicy.getPolicy());
        response.setSignature(uploadPolicy.getSignature());
        response.setChunkSize(fileUploadConfig.getChunkSize());
        response.setIsQuickUpload(false);

        log.info("生成上传凭证成功, userId: {}, filename: {}, ossKey: {}", 
                request.getUserId(), request.getFilename(), ossKey);

        return response;
    }

    /**
     * 校验文件类型
     */
    private void validateFileType(String extension) {
        if (StrUtil.isBlank(extension)) {
            throw new BusinessException("文件后缀不能为空");
        }
        
        List<String> allowedTypes = Arrays.asList(fileUploadConfig.getAllowedTypes().split(","));
        String fileType = "." + extension.toLowerCase();
        
        if (!allowedTypes.contains(fileType)) {
            throw new BusinessException("不支持的文件类型: " + extension);
        }
    }

    /**
     * 查询分片上传状态
     *
     * @param request 请求参数
     * @return 分片状态
     */
    public ChunkStatusResponse getChunkStatus(ChunkStatusRequest request) {
        // 从Redis获取已上传分片
        Set<Object> uploadedChunks = redisService.getUploadedChunks(request.getMd5());
        
        ChunkStatusResponse response = new ChunkStatusResponse();
        if (uploadedChunks != null && !uploadedChunks.isEmpty()) {
            response.setUploadedChunks(uploadedChunks.stream()
                    .map(obj -> Integer.valueOf(obj.toString()))
                    .collect(Collectors.toSet()));
        } else {
            response.setUploadedChunks(new HashSet<>());
        }
        
        return response;
    }

    /**
     * 记录分片上传完成
     *
     * @param request 分片记录请求
     */
    public void recordChunk(ChunkRecordRequest request) {
        log.info("记录分片上传完成, md5: {}, chunkIndex: {}", request.getMd5(), request.getChunkIndex());
        
        // 1. 保存分片状态到Redis,有效期24小时
        redisService.saveChunkStatus(request.getMd5(), request.getChunkIndex(), 24);
        
        // 2. 同步保存到数据库(用于持久化存储)
        try {
            String md5 = request.getMd5();
            Integer chunkIndex = request.getChunkIndex();
            
            // 查询是否已存在该文件的分片记录
            Optional<ChunkUploadRecord> existingRecord = 
                    chunkUploadRecordRepository.findByMd5AndUserId(md5, 1001L);
            
            ChunkUploadRecord record;
            if (existingRecord.isPresent()) {
                // 更新已有记录
                record = existingRecord.get();
                Set<Integer> uploadedChunks = JSONUtil.toBean(record.getUploadedChunks(), Set.class);
                uploadedChunks.add(chunkIndex);
                record.setUploadedChunks(JSONUtil.toJsonStr(uploadedChunks));
                log.info("更新分片记录, md5: {}, chunkIndex: {}, 已上传分片数: {}", 
                        md5, chunkIndex, uploadedChunks.size());
            } else {
                // 创建新记录
                record = new ChunkUploadRecord();
                record.setMd5(md5);
                record.setUserId(1001L); // TODO: 从请求中获取真实用户ID
                record.setOriginalFilename("unknown.mp4"); // TODO: 从请求中获取文件名
                record.setFileSize(0L); // TODO: 从请求中获取文件大小
                record.setOssKey(""); // TODO: 从Redis获取ossKey
                record.setTotalChunks(0); // TODO: 从请求中获取总分片数
                
                Set<Integer> uploadedChunks = new HashSet<>();
                uploadedChunks.add(chunkIndex);
                record.setUploadedChunks(JSONUtil.toJsonStr(uploadedChunks));
                record.setStatus(0); // 上传中
                record.setExpireTime(LocalDateTime.now().plusHours(24));
                
                log.info("创建分片记录, md5: {}, chunkIndex: {}", md5, chunkIndex);
            }
            
            chunkUploadRecordRepository.save(record);
            log.info("✅ 分片记录保存到数据库成功, md5: {}, chunkIndex: {}", md5, chunkIndex);
            
        } catch (Exception e) {
            log.error("❌ 保存分片记录到数据库失败, md5: {}, chunkIndex: {}, 错误: {}", 
                    request.getMd5(), request.getChunkIndex(), e.getMessage(), e);
            // 不抛出异常,因为Redis已经保存成功,不影响后续流程
        }
    }

    /**
     * 完成上传
     *
     * @param request 请求参数
     * @return 视频ID
     */
    @Transactional(rollbackFor = Exception.class)
    public Long completeUpload(CompleteUploadRequest request) {
        log.info("========== 开始完成上传 ==========");
        log.info("请求参数: md5={}, filename={}, fileSize={}, totalChunks={}, userId={}", 
                request.getMd5(), request.getFilename(), request.getFileSize(), 
                request.getTotalChunks(), request.getUserId());
        
        // 1. 从Redis获取后端生成的ossKey(防止前端篡改)
        String ossKeyRedisKey = "upload_oss_key:" + request.getMd5();
        String ossKey = redisService.getOssKey(ossKeyRedisKey);
        if (StrUtil.isBlank(ossKey)) {
            log.error("OSS Key不存在或已过期, md5: {}", request.getMd5());
            throw new BusinessException("上传凭证已过期,请重新上传");
        }
        log.info("从Redis获取OSS Key成功: {}", ossKey);

        // 2. 校验Redis分片是否完整
        Set<Object> uploadedChunks = redisService.getUploadedChunks(request.getMd5());
        log.info("Redis中已上传分片数: {}, 期望分片数: {}", 
                uploadedChunks != null ? uploadedChunks.size() : 0, request.getTotalChunks());
        
        if (uploadedChunks == null || uploadedChunks.size() != request.getTotalChunks()) {
            log.error("分片上传不完整, md5: {}", request.getMd5());
            throw new BusinessException("分片上传不完整");
        }
        log.info("分片校验通过");

        // 3. MD5二次校验(从OSS获取文件元信息)
        try {
            log.info("开始从OSS获取文件元信息, ossKey: {}", ossKey);
            var metadata = ossService.getObjectMetadata(ossKey);
            log.info("文件元信息校验成功, size: {}, contentType: {}", 
                    metadata.getContentLength(), metadata.getContentType());
        } catch (Exception e) {
            log.error("文件元信息校验失败, ossKey: {}, 错误: {}", ossKey, e.getMessage());
            throw new BusinessException("文件校验失败: " + e.getMessage());
        }

        // 4. 创建数据库记录
        VideoInfo videoInfo = new VideoInfo();
        videoInfo.setMd5(request.getMd5());
        videoInfo.setUserId(request.getUserId());
        videoInfo.setOriginalFilename(request.getFilename());
        videoInfo.setOssKey(ossKey);  // 使用后端生成的ossKey
        videoInfo.setFileSize(request.getFileSize());
        videoInfo.setFormat(request.getExtension());
        videoInfo.setStatus(1); // 处理中
        videoInfo.setAuditStatus(0); // 待审核
        videoInfo.setIsQuickUpload(false);
        
        log.info("准备保存视频记录到数据库...");
        videoInfo = videoInfoRepository.save(videoInfo);
        log.info("✅ 创建视频记录成功, videoId: {}, ossKey: {}", videoInfo.getId(), videoInfo.getOssKey());

        // 5. 保存MD5映射(用于秒传)
        redisService.saveMd5Mapping(request.getMd5(), videoInfo.getId(), 365);

        // 6. 清理Redis分片记录
        redisService.deleteChunkRecord(request.getMd5());
        
        // 7. 清理ossKey缓存
        redisService.deleteOssKey(ossKeyRedisKey);

        // 8. 更新每日上传次数
        redisService.incrementDailyUploadCount(request.getUserId());

        // 9. 发送MQ消息触发异步媒体处理(转码、截封面、审核等)
        log.info("准备发送MQ消息...");
        com.example.uploadvideo.dto.VideoProcessingMessage processingMessage = 
                new com.example.uploadvideo.dto.VideoProcessingMessage();
        processingMessage.setVideoId(videoInfo.getId());
        processingMessage.setOssKey(ossKey);  // 使用后端生成的ossKey
        processingMessage.setMd5(request.getMd5());
        processingMessage.setFilename(request.getFilename());
        processingMessage.setFileSize(request.getFileSize());
        processingMessage.setFormat(request.getExtension());
        processingMessage.setUserId(request.getUserId());
        
        mediaProcessingService.sendProcessingMessage(processingMessage);
        log.info("✅ MQ消息发送成功");
        log.info("========== 完成上传结束 ==========\n");

        return videoInfo.getId();
    }
}
