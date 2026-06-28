package com.example.uploadvideo.repository;

import com.example.uploadvideo.entity.ChunkUploadRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface ChunkUploadRecordRepository extends JpaRepository<ChunkUploadRecord, Long> {

    /**
     * 根据MD5和用户ID查询
     */
    Optional<ChunkUploadRecord> findByMd5AndUserId(String md5, Long userId);

    /**
     * 查询过期的分片记录
     */
    List<ChunkUploadRecord> findByExpireTimeBeforeAndStatus(LocalDateTime expireTime, Integer status);

    /**
     * 根据状态查询
     */
    List<ChunkUploadRecord> findByStatus(Integer status);
}
