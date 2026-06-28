package com.example.uploadvideo.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

/**
 * 视频信息实体
 */
@Data
@Entity
@Table(name = "video_info", indexes = {
    @Index(name = "idx_md5", columnList = "md5"),
    @Index(name = "idx_user_id", columnList = "user_id"),
    @Index(name = "idx_status", columnList = "status"),
    @Index(name = "idx_create_time", columnList = "create_time")
})
public class VideoInfo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 文件MD5值
     */
    @Column(nullable = false, length = 64)
    private String md5;

    /**
     * 用户ID
     */
    @Column(nullable = false)
    private Long userId;

    /**
     * 原始文件名
     */
    @Column(nullable = false, length = 255)
    private String originalFilename;

    /**
     * OSS存储Key
     */
    @Column(nullable = false, length = 500)
    private String ossKey;

    /**
     * CDN播放地址
     */
    @Column(length = 1000)
    private String cdnUrl;

    /**
     * 封面图URL
     */
    @Column(length = 500)
    private String coverUrl;

    /**
     * 视频时长(秒)
     */
    private Integer duration;

    /**
     * 文件大小(字节)
     */
    @Column(nullable = false)
    private Long fileSize;

    /**
     * 视频格式(mp4, mov, avi等)
     */
    @Column(length = 20)
    private String format;

    /**
     * 分辨率(如1920x1080)
     */
    @Column(length = 20)
    private String resolution;

    /**
     * 多清晰度地址JSON
     */
    @Column(columnDefinition = "TEXT")
    private String multiQualityUrls;

    /**
     * 审核状态: 0-待审核 1-审核通过 2-审核拒绝 3-疑似违规
     */
    @Column(nullable = false)
    private Integer auditStatus = 0;

    /**
     * 视频状态: 0-上传中 1-处理中 2-正常 3-封禁 4-已删除
     */
    @Column(nullable = false)
    private Integer status = 0;

    /**
     * 违规次数
     */
    private Integer violationCount = 0;

    /**
     * 是否秒传
     */
    private Boolean isQuickUpload = false;

    /**
     * 上传时间
     */
    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @UpdateTimestamp
    @Column(nullable = false)
    private LocalDateTime updateTime;

    /**
     * 审核时间
     */
    private LocalDateTime auditTime;

    /**
     * 备注
     */
    @Column(length = 500)
    private String remark;
}
