package com.example.uploadvideo.dto;

import lombok.Data;
import java.util.Set;

/**
 * 分片上传状态响应
 */
@Data
public class ChunkStatusResponse {

    /**
     * 已上传的分片索引集合
     */
    private Set<Integer> uploadedChunks;

    /**
     * 总分片数
     */
    private Integer totalChunks;
}
