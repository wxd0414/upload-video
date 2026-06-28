package com.example.uploadvideo.dto;

import lombok.Data;
import java.io.Serializable;

/**
 * 视频处理消息
 */
@Data
public class VideoProcessingMessage implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 视频ID
     */
    private Long videoId;

    /**
     * OSS存储Key
     */
    private String ossKey;

    /**
     * 文件MD5
     */
    private String md5;

    /**
     * 文件名
     */
    private String filename;

    /**
     * 文件大小
     */
    private Long fileSize;

    /**
     * 文件格式
     */
    private String format;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 消息创建时间
     */
    private Long createTime;
}
