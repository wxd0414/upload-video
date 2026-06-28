package com.example.uploadvideo.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.util.List;

/**
 * 完成上传请求
 */
@Data
public class CompleteUploadRequest {

    /**
     * 文件MD5
     */
    @NotBlank(message = "文件MD5不能为空")
    private String md5;

    /**
     * 文件名
     */
    @NotBlank(message = "文件名不能为空")
    private String filename;

    /**
     * 文件大小(字节)
     */
    @NotNull(message = "文件大小不能为空")
    private Long fileSize;

    /**
     * 文件后缀
     */
    @NotBlank(message = "文件后缀不能为空")
    private String extension;

    /**
     * 用户ID
     */
    @NotNull(message = "用户ID不能为空")
    private Long userId;

    /**
     * 总分片数
     */
    @NotNull(message = "总分片数不能为空")
    private Integer totalChunks;

    /**
     * 分片ETag列表
     */
    private List<String> partETags;
}
