package com.example.uploadvideo.controller;

import com.example.uploadvideo.common.Result;
import com.example.uploadvideo.entity.VideoInfo;
import com.example.uploadvideo.repository.VideoInfoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 视频查询控制器
 */
@RestController
@RequestMapping("/api/video")
@RequiredArgsConstructor
public class VideoController {

    private final VideoInfoRepository videoInfoRepository;

    /**
     * 获取视频列表
     *
     * @param page 页码(从0开始)
     * @param size 每页大小
     * @param status 状态筛选(可选)
     * @return 视频列表
     */
    @GetMapping("/list")
    public Result<Map<String, Object>> getVideoList(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Integer status) {
        
        PageRequest pageRequest = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createTime"));
        
        Page<VideoInfo> videoPage;
        if (status != null) {
            videoPage = videoInfoRepository.findByUserIdAndStatus(1001L, status, pageRequest);
        } else {
            videoPage = videoInfoRepository.findAll(pageRequest);
        }
        
        Map<String, Object> result = new HashMap<>();
        result.put("list", videoPage.getContent());
        result.put("total", videoPage.getTotalElements());
        result.put("page", page);
        result.put("size", size);
        result.put("totalPages", videoPage.getTotalPages());
        
        return Result.success(result);
    }

    /**
     * 获取视频详情
     *
     * @param id 视频ID
     * @return 视频详情
     */
    @GetMapping("/{id}")
    public Result<VideoInfo> getVideoDetail(@PathVariable Long id) {
        VideoInfo video = videoInfoRepository.findById(id).orElse(null);
        if (video == null) {
            return Result.error("视频不存在");
        }
        return Result.success(video);
    }

    /**
     * 根据MD5查询视频
     *
     * @param md5 文件MD5
     * @return 视频信息
     */
    @GetMapping("/md5/{md5}")
    public Result<VideoInfo> getVideoByMd5(@PathVariable String md5) {
        VideoInfo video = videoInfoRepository.findByMd5(md5).orElse(null);
        if (video == null) {
            return Result.error("视频不存在");
        }
        return Result.success(video);
    }

    /**
     * 删除视频(逻辑删除)
     *
     * @param id 视频ID
     * @return 删除结果
     */
    @DeleteMapping("/{id}")
    public Result<Void> deleteVideo(@PathVariable Long id) {
        VideoInfo video = videoInfoRepository.findById(id).orElse(null);
        if (video == null) {
            return Result.error("视频不存在");
        }
        
        video.setStatus(4); // 4-已删除
        videoInfoRepository.save(video);
        
        return Result.success();
    }
}
