package com.example.uploadvideo.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

/**
 * 分片上传记录实体
 */
@Data
@Entity
@Table(name = "chunk_upload_record", indexes = {
    @Index(name = "idx_md5", columnList = "md5"),
    @Index(name = "idx_create_time", columnList = "create_time")
})
public class ChunkUploadRecord {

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
     * 文件大小(字节)
     */
    @Column(nullable = false)
    private Long fileSize;

    /**
     * OSS存储Key
     */
    @Column(nullable = false, length = 500)
    private String ossKey;

    /**
     * 总分片数
     */
    @Column(nullable = false)
    private Integer totalChunks;

    /**
     * 已上传分片集合(JSON格式)
     */
    @Column(columnDefinition = "TEXT")
    private String uploadedChunks;

    /**
     * 上传状态: 0-上传中 1-已完成 2-已过期
     */
    @Column(nullable = false)
    private Integer status = 0;

    /**
     * 创建时间
     */
    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;

    /**
     * 过期时间
     */
    private LocalDateTime expireTime;
}
