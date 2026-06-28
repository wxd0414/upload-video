package com.example.uploadvideo.controller;

import com.example.uploadvideo.common.Result;
import com.example.uploadvideo.dto.*;
import com.example.uploadvideo.service.VideoUploadService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 视频上传控制器
 */
@RestController
@RequestMapping("/api/video/upload")
@RequiredArgsConstructor
public class VideoUploadController {

    private final VideoUploadService videoUploadService;

    /**
     * 获取上传凭证
     *
     * @param request 请求参数
     * @return 上传凭证
     */
    @PostMapping("/policy")
    public Result<UploadPolicyResponse> getUploadPolicy(@Valid @RequestBody UploadPolicyRequest request) {
        UploadPolicyResponse response = videoUploadService.getUploadPolicy(request);
        return Result.success(response);
    }

    /**
     * 查询分片上传状态
     *
     * @param request 请求参数
     * @return 分片状态
     */
    @PostMapping("/chunk/status")
    public Result<ChunkStatusResponse> getChunkStatus(@Valid @RequestBody ChunkStatusRequest request) {
        ChunkStatusResponse response = videoUploadService.getChunkStatus(request);
        return Result.success(response);
    }

    /**
     * 记录分片上传完成
     *
     * @param request 分片记录请求
     * @return 成功
     */
    @PostMapping("/chunk/record")
    public Result<Void> recordChunk(@RequestBody ChunkRecordRequest request) {
        videoUploadService.recordChunk(request);
        return Result.success();
    }

    /**
     * 完成上传
     *
     * @param request 请求参数
     * @return 视频ID
     */
    @PostMapping("/complete")
    public Result<Long> completeUpload(@Valid @RequestBody CompleteUploadRequest request) {
        Long videoId = videoUploadService.completeUpload(request);
        return Result.success(videoId);
    }
}
