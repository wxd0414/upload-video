package com.example.uploadvideo.repository;

import com.example.uploadvideo.entity.VideoInfo;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface VideoInfoRepository extends JpaRepository<VideoInfo, Long> {

    /**
     * 根据MD5查询视频
     */
    Optional<VideoInfo> findByMd5(String md5);

    /**
     * 根据用户ID和状态分页查询
     */
    Page<VideoInfo> findByUserIdAndStatus(Long userId, Integer status, Pageable pageable);

    /**
     * 根据审核状态查询
     */
    Page<VideoInfo> findByAuditStatus(Integer auditStatus, Pageable pageable);
}
