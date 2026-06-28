package com.example.uploadvideo.dto;

import lombok.Data;

/**
 * 分片记录请求
 */
@Data
public class ChunkRecordRequest {

    /**
     * 文件MD5
     */
    private String md5;

    /**
     * 分片索引(从0开始)
     */
    private Integer chunkIndex;
}
