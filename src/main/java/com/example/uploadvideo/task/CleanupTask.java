package com.example.uploadvideo.task;

import com.example.uploadvideo.entity.ChunkUploadRecord;
import com.example.uploadvideo.repository.ChunkUploadRecordRepository;
import com.example.uploadvideo.service.OssService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 定时任务 - 清理垃圾资源
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class CleanupTask {

    private final ChunkUploadRecordRepository chunkUploadRecordRepository;
    private final OssService ossService;

    /**
     * 清理24小时未完成的分片上传记录
     * 每天凌晨2点执行
     */
    @Scheduled(cron = "0 0 2 * * ?")
    public void cleanupExpiredChunks() {
        log.info("开始清理过期分片上传记录");
        
        try {
            LocalDateTime expireTime = LocalDateTime.now().minusHours(24);
            
            // 查询过期的分片记录
            List<ChunkUploadRecord> expiredRecords = chunkUploadRecordRepository
                    .findByExpireTimeBeforeAndStatus(expireTime, 0);
            
            if (expiredRecords.isEmpty()) {
                log.info("没有需要清理的过期分片记录");
                return;
            }
            
            log.info("找到{}条过期分片记录,开始清理", expiredRecords.size());
            
            for (ChunkUploadRecord record : expiredRecords) {
                try {
                    // 1. 删除OSS上的分片文件
                    ossService.abortMultipartUpload(record.getOssKey(), "uploadId"); // 实际项目中需要保存uploadId
                    
                    // 2. 更新数据库状态为已过期
                    record.setStatus(2); // 2-已过期
                    chunkUploadRecordRepository.save(record);
                    
                    log.info("清理分片记录成功, md5: {}, ossKey: {}", 
                            record.getMd5(), record.getOssKey());
                } catch (Exception e) {
                    log.error("清理分片记录失败, id: {}", record.getId(), e);
                }
            }
            
            log.info("清理过期分片上传记录完成");
            
        } catch (Exception e) {
            log.error("清理过期分片上传记录异常", e);
        }
    }

    /**
     * 清理7天前已删除的视频文件
     * 每天凌晨3点执行
     */
    @Scheduled(cron = "0 0 3 * * ?")
    public void cleanupDeletedVideos() {
        log.info("开始清理已删除视频文件");
        
        try {
            // TODO: 查询7天前标记为删除的视频
            // List<VideoInfo> deletedVideos = videoInfoRepository
            //         .findByStatusAndUpdateTimeBefore(4, LocalDateTime.now().minusDays(7));
            
            // for (VideoInfo video : deletedVideos) {
            //     try {
            //         // 删除OSS文件
            //         ossService.deleteObject(video.getOssKey());
            //         
            //         // 物理删除数据库记录
            //         videoInfoRepository.delete(video);
            //         
            //         log.info("清理已删除视频成功, videoId: {}", video.getId());
            //     } catch (Exception e) {
            //         log.error("清理已删除视频失败, videoId: {}", video.getId(), e);
            //     }
            // }
            
            log.info("清理已删除视频文件完成");
            
        } catch (Exception e) {
            log.error("清理已删除视频文件异常", e);
        }
    }

    /**
     * 冷视频归档 - 将30天未访问的视频迁移到低频存储
     * 每周日凌晨4点执行
     */
    @Scheduled(cron = "0 0 4 ? * SUN")
    public void archiveColdVideos() {
        log.info("开始归档冷视频");
        
        try {
            // TODO: 查询30天未访问的视频
            // 调用云厂商API将标准存储转为低频访问存储
            // 可以节省约70%的存储费用
            
            log.info("归档冷视频完成");
            
        } catch (Exception e) {
            log.error("归档冷视频异常", e);
        }
    }
}
