-- 创建数据库
CREATE DATABASE IF NOT EXISTS video_upload DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE video_upload;

-- 视频信息表
CREATE TABLE IF NOT EXISTS video_info (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    md5 VARCHAR(64) NOT NULL COMMENT '文件MD5值',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    original_filename VARCHAR(255) NOT NULL COMMENT '原始文件名',
    oss_key VARCHAR(500) NOT NULL COMMENT 'OSS存储Key',
    cdn_url VARCHAR(1000) COMMENT 'CDN播放地址',
    cover_url VARCHAR(500) COMMENT '封面图URL',
    duration INT COMMENT '视频时长(秒)',
    file_size BIGINT NOT NULL COMMENT '文件大小(字节)',
    format VARCHAR(20) COMMENT '视频格式(mp4, mov, avi等)',
    resolution VARCHAR(20) COMMENT '分辨率(如1920x1080)',
    multi_quality_urls TEXT COMMENT '多清晰度地址JSON',
    audit_status INT NOT NULL DEFAULT 0 COMMENT '审核状态: 0-待审核 1-审核通过 2-审核拒绝 3-疑似违规',
    status INT NOT NULL DEFAULT 0 COMMENT '视频状态: 0-上传中 1-处理中 2-正常 3-封禁 4-已删除',
    violation_count INT DEFAULT 0 COMMENT '违规次数',
    is_quick_upload TINYINT(1) DEFAULT 0 COMMENT '是否秒传',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '上传时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    audit_time DATETIME COMMENT '审核时间',
    remark VARCHAR(500) COMMENT '备注',
    
    INDEX idx_md5 (md5),
    INDEX idx_user_id (user_id),
    INDEX idx_status (status),
    INDEX idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='视频信息表';

-- 分片上传记录表
CREATE TABLE IF NOT EXISTS chunk_upload_record (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    md5 VARCHAR(64) NOT NULL COMMENT '文件MD5值',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    original_filename VARCHAR(255) NOT NULL COMMENT '原始文件名',
    file_size BIGINT NOT NULL COMMENT '文件大小(字节)',
    oss_key VARCHAR(500) NOT NULL COMMENT 'OSS存储Key',
    total_chunks INT NOT NULL COMMENT '总分片数',
    uploaded_chunks TEXT COMMENT '已上传分片集合(JSON格式)',
    status INT NOT NULL DEFAULT 0 COMMENT '上传状态: 0-上传中 1-已完成 2-已过期',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME COMMENT '更新时间',
    expire_time DATETIME COMMENT '过期时间',
    
    INDEX idx_md5 (md5),
    INDEX idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='分片上传记录表';
