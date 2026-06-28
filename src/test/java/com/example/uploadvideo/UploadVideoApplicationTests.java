package com.example.uploadvideo;

import com.example.uploadvideo.dto.UploadPolicyRequest;
import com.example.uploadvideo.dto.UploadPolicyResponse;
import com.example.uploadvideo.service.VideoUploadService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class UploadVideoApplicationTests {

    @Autowired
    private VideoUploadService videoUploadService;

    @Test
    void contextLoads() {
        // 测试Spring容器是否正常加载
        assert videoUploadService != null;
    }

    @Test
    void testGetUploadPolicy() {
        // 测试获取上传凭证
        UploadPolicyRequest request = new UploadPolicyRequest();
        request.setMd5("d41d8cd98f00b204e9800998ecf8427e");
        request.setFilename("test.mp4");
        request.setFileSize(10485760L);
        request.setExtension("mp4");
        request.setUserId(1001L);

        try {
            UploadPolicyResponse response = videoUploadService.getUploadPolicy(request);
            System.out.println("获取上传凭证成功: " + response);
        } catch (Exception e) {
            System.err.println("获取上传凭证失败: " + e.getMessage());
        }
    }
}
