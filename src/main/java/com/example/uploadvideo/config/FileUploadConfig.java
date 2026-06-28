package com.example.uploadvideo.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "file.upload")
public class FileUploadConfig {

    /**
     * 最大文件大小(字节) 默认1GB
     */
    private Long maxSize = 1073741824L;

    /**
     * 分片大小(字节) 默认2MB
     */
    private Long chunkSize = 2097152L;

    /**
     * 允许的文件类型
     */
    private String allowedTypes = ".mp4,.mov,.avi,.wmv,.flv,.mkv";
}
