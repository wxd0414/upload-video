package com.example.uploadvideo.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 获取上传凭证请求
 */
@Data
public class UploadPolicyRequest {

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
     * 用户ID(实际项目中从Token获取)
     */
    @NotNull(message = "用户ID不能为空")
    private Long userId;
}
