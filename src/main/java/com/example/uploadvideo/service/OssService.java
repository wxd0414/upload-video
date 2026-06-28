package com.example.uploadvideo.service;

import com.aliyun.oss.OSS;
import com.aliyun.oss.OSSClientBuilder;
import com.aliyun.oss.model.*;
import com.example.uploadvideo.config.OssConfig;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;
import java.io.ByteArrayInputStream;
import java.util.List;

/**
 * 阿里云OSS服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OssService {

    private final OssConfig ossConfig;

    private OSS ossClient;

    @PostConstruct
    public void init() {
        this.ossClient = new OSSClientBuilder().build(
                ossConfig.getEndpoint(),
                ossConfig.getAccessKeyId(),
                ossConfig.getAccessKeySecret()
        );
        log.info("OSS客户端初始化成功, endpoint: {}, bucket: {}", 
                ossConfig.getEndpoint(), ossConfig.getBucketName());
    }

    /**
     * 生成临时上传凭证(Policy + Signature)
     *
     * @param key OSS存储Key
     * @param expireSeconds 过期时间(秒)
     * @return Policy和Signature
     */
    public UploadPolicy generateUploadPolicy(String key, long expireSeconds) {
        try {
            // 设置policy过期时间
            long expirationTime = System.currentTimeMillis() + expireSeconds * 1000;
            
            // 构建Policy
            String policy = "{\"expiration\":\"" + 
                    new java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'")
                            .format(new java.util.Date(expirationTime)) + 
                    "\",\"conditions\":[[\"content-length-range\",0," + 
                    1024 * 1024 * 1024 + "],[\"eq\",\"$key\",\"" + key + "\"]]}";
            
            // 使用Base64编码
            String base64Policy = java.util.Base64.getEncoder().encodeToString(policy.getBytes());
            
            // 使用HMAC-SHA1签名
            javax.crypto.Mac mac = javax.crypto.Mac.getInstance("HmacSHA1");
            mac.init(new javax.crypto.spec.SecretKeySpec(
                    ossConfig.getAccessKeySecret().getBytes(), "HmacSHA1"));
            byte[] signData = mac.doFinal(base64Policy.getBytes());
            String signature = java.util.Base64.getEncoder().encodeToString(signData);
            
            UploadPolicy uploadPolicy = new UploadPolicy();
            uploadPolicy.setOssEndpoint(ossConfig.getEndpoint());
            uploadPolicy.setBucketName(ossConfig.getBucketName());
            uploadPolicy.setKey(key);
            uploadPolicy.setAccessKeyId(ossConfig.getAccessKeyId());
            uploadPolicy.setPolicy(base64Policy);
            uploadPolicy.setSignature(signature);
            
            return uploadPolicy;
        } catch (Exception e) {
            log.error("生成上传凭证失败", e);
            throw new RuntimeException("生成上传凭证失败", e);
        }
    }

    /**
     * 合并分片
     *
     * @param key OSS存储Key
     * @param uploadId 上传ID
     * @param partETags 分片ETag列表
     */
    public void completeMultipartUpload(String key, String uploadId, List<PartETag> partETags) {
        try {
            CompleteMultipartUploadRequest completeRequest = new CompleteMultipartUploadRequest(
                    ossConfig.getBucketName(), key, uploadId, partETags);
            ossClient.completeMultipartUpload(completeRequest);
            log.info("分片合并成功, key: {}", key);
        } catch (Exception e) {
            log.error("合并分片失败, key: {}", key, e);
            throw new RuntimeException("合并分片失败", e);
        }
    }

    /**
     * 获取文件元信息(用于MD5校验)
     *
     * @param key OSS存储Key
     * @return 文件元信息
     */
    public ObjectMetadata getObjectMetadata(String key) {
        try {
            return ossClient.getObjectMetadata(ossConfig.getBucketName(), key);
        } catch (Exception e) {
            log.error("获取文件元信息失败, key: {}", key, e);
            throw new RuntimeException("获取文件元信息失败", e);
        }
    }

    /**
     * 删除文件
     *
     * @param key OSS存储Key
     */
    public void deleteObject(String key) {
        try {
            ossClient.deleteObject(ossConfig.getBucketName(), key);
            log.info("文件删除成功, key: {}", key);
        } catch (Exception e) {
            log.error("删除文件失败, key: {}", key, e);
            throw new RuntimeException("删除文件失败", e);
        }
    }

    /**
     * 获取CDN访问URL
     *
     * @param key OSS存储Key
     * @return CDN URL
     */
    public String getCdnUrl(String key) {
        return ossConfig.getDomain() + "/" + key;
    }

    /**
     * 初始化分片上传
     *
     * @param key OSS存储Key
     * @return 上传ID
     */
    public String initiateMultipartUpload(String key) {
        try {
            InitiateMultipartUploadRequest request = new InitiateMultipartUploadRequest(
                    ossConfig.getBucketName(), key);
            InitiateMultipartUploadResult result = ossClient.initiateMultipartUpload(request);
            return result.getUploadId();
        } catch (Exception e) {
            log.error("初始化分片上传失败, key: {}", key, e);
            throw new RuntimeException("初始化分片上传失败", e);
        }
    }

    /**
     * 上传分片
     *
     * @param key OSS存储Key
     * @param uploadId 上传ID
     * @param partNumber 分片编号
     * @param inputStream 输入流
     * @param size 分片大小
     * @return PartETag
     */
    public PartETag uploadPart(String key, String uploadId, int partNumber, 
                               java.io.InputStream inputStream, long size) {
        try {
            UploadPartRequest uploadPartRequest = new UploadPartRequest();
            uploadPartRequest.setBucketName(ossConfig.getBucketName());
            uploadPartRequest.setKey(key);
            uploadPartRequest.setUploadId(uploadId);
            uploadPartRequest.setInputStream(inputStream);
            uploadPartRequest.setPartSize(size);
            uploadPartRequest.setPartNumber(partNumber);
            
            UploadPartResult uploadPartResult = ossClient.uploadPart(uploadPartRequest);
            return uploadPartResult.getPartETag();
        } catch (Exception e) {
            log.error("上传分片失败, key: {}, partNumber: {}", key, partNumber, e);
            throw new RuntimeException("上传分片失败", e);
        }
    }

    /**
     * 取消分片上传
     *
     * @param key OSS存储Key
     * @param uploadId 上传ID
     */
    public void abortMultipartUpload(String key, String uploadId) {
        try {
            AbortMultipartUploadRequest request = new AbortMultipartUploadRequest(
                    ossConfig.getBucketName(), key, uploadId);
            ossClient.abortMultipartUpload(request);
            log.info("取消分片上传成功, key: {}, uploadId: {}", key, uploadId);
        } catch (Exception e) {
            log.error("取消分片上传失败, key: {}, uploadId: {}", key, uploadId, e);
        }
    }

    /**
     * 上传凭证响应类
     */
    @lombok.Data
    public static class UploadPolicy {
        private String ossEndpoint;
        private String bucketName;
        private String key;
        private String accessKeyId;
        private String policy;
        private String signature;
    }
}
