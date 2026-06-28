package com.example.uploadvideo.dto;

import lombok.Data;

/**
 * 上传凭证响应
 */
@Data
public class UploadPolicyResponse {

    /**
     * OSS Endpoint
     */
    private String endpoint;

    /**
     * Bucket名称
     */
    private String bucketName;

    /**
     * 存储Key
     */
    private String key;

    /**
     * Access Key ID
     */
    private String accessKeyId;

    /**
     * Policy
     */
    private String policy;

    /**
     * Signature
     */
    private String signature;

    /**
     * 分片大小(字节)
     */
    private Long chunkSize;

    /**
     * 是否秒传
     */
    private Boolean isQuickUpload;

    /**
     * 秒传时的视频ID
     */
    private Long videoId;

    /**
     * CDN地址
     */
    private String cdnUrl;
}
