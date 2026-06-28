package com.example.uploadvideo.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 分片上传状态查询请求
 */
@Data
public class ChunkStatusRequest {

    /**
     * 文件MD5
     */
    @NotBlank(message = "文件MD5不能为空")
    private String md5;

    /**
     * 用户ID
     */
    //@NotNull(message = "用户ID不能为空")
    private Long userId;
}
