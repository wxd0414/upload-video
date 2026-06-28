# 视频上传系统 - 生产完整落地方案

## 项目简介

基于Spring Boot的视频上传系统,采用**前端直传云存储**架构,实现高并发、高可用、安全的视频上传服务。

## 核心特性

✅ **秒传功能** - 基于MD5去重,避免重复上传  
✅ **断点续传** - Redis记录分片状态,支持刷新/断网后续传  
✅ **分片上传** - 2MB分片并行上传,不占服务器带宽  
✅ **异步处理** - MQ触发转码、截封面、审核,不阻塞接口  
✅ **CDN加速** - 视频播放通过CDN分发,秒开不卡顿  
✅ **安全防刷** - 限流、临时签名、内容审核多重防护  
✅ **定时清理** - 自动清理垃圾资源,节省存储成本  

## 技术栈

- **后端框架**: Spring Boot 3.5.16 + Java 17
- **数据库**: MySQL 8.0 + JPA
- **缓存**: Redis (限流/分片记录/秒传)
- **消息队列**: RocketMQ (异步媒体处理)
- **对象存储**: 阿里云OSS (前端直传)
- **工具类**: Hutool、Lombok

## 项目结构

```
src/main/java/com/example/uploadvideo/
├── common/                  # 通用类
│   └── Result.java         # 统一响应结果
├── config/                  # 配置类
│   ├── FileUploadConfig.java    # 文件上传配置
│   ├── OssConfig.java           # OSS配置
│   ├── RocketMQProperties.java  # RocketMQ配置
│   ├── RocketMQConstants.java   # RocketMQ常量
│   └── RedisConfig.java         # Redis配置
├── consumer/                # 消息消费者
│   └── VideoProcessingConsumer.java  # 视频处理消费者
├── controller/              # 控制器
│   └── VideoUploadController.java    # 视频上传接口
├── dto/                     # 数据传输对象
│   ├── UploadPolicyRequest.java      # 获取凭证请求
│   ├── UploadPolicyResponse.java     # 上传凭证响应
│   ├── ChunkStatusRequest.java       # 分片状态请求
│   ├── ChunkStatusResponse.java      # 分片状态响应
│   ├── CompleteUploadRequest.java    # 完成上传请求
│   └── VideoProcessingMessage.java   # 视频处理消息
├── entity/                  # 实体类
│   ├── VideoInfo.java               # 视频信息
│   └── ChunkUploadRecord.java       # 分片上传记录
├── exception/               # 异常处理
│   ├── BusinessException.java       # 业务异常
│   └── GlobalExceptionHandler.java  # 全局异常处理器
├── repository/              # 数据访问层
│   ├── VideoInfoRepository.java
│   └── ChunkUploadRecordRepository.java
├── service/                 # 服务层
│   ├── OssService.java              # OSS服务
│   ├── RedisService.java            # Redis服务
│   ├── VideoUploadService.java      # 视频上传服务
│   └── MediaProcessingService.java  # 媒体处理服务
├── task/                    # 定时任务
│   └── CleanupTask.java             # 清理垃圾资源
└── UploadVideoApplication.java      # 启动类
```

## 快速开始

### 1. 环境要求

- JDK 17+
- Maven 3.6+
- MySQL 8.0+
- Redis 6.0+
- RocketMQ 4.9+
- 阿里云OSS账号

### 2. 配置修改

编辑 `src/main/resources/application.yml`:

```yaml
# MySQL配置
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/video_upload
    username: root
    password: root

# Redis配置
  data:
    redis:
      host: localhost
      port: 6379

# RocketMQ配置
  rocketmq:
    name-server: localhost:9876
    producer:
      group: video-upload-producer-group

# 阿里云OSS配置(替换为你的真实配置)
aliyun:
  oss:
    endpoint: oss-cn-hangzhou.aliyuncs.com
    access-key-id: your-access-key-id
    access-key-secret: your-access-key-secret
    bucket-name: your-bucket-name
    domain: https://your-bucket-name.oss-cn-hangzhou.aliyuncs.com
```

### 3. 创建数据库

```sql
CREATE DATABASE video_upload DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

### 4. 编译运行

```bash
mvn clean package
java -jar target/upload-video-0.0.1-SNAPSHOT.jar
```

或直接运行:

```bash
mvn spring-boot:run
```

### 5. 访问前端页面

启动后端服务后,在浏览器中访问:

```
http://localhost:8080/upload.html
```

即可看到视频上传页面。

## API接口

### 1. 获取上传凭证

**接口**: `POST /api/video/upload/policy`

**请求参数**:
```json
{
  "md5": "d41d8cd98f00b204e9800998ecf8427e",
  "filename": "test.mp4",
  "fileSize": 10485760,
  "extension": "mp4",
  "userId": 1001
}
```

**响应**:
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "endpoint": "oss-cn-hangzhou.aliyuncs.com",
    "bucketName": "your-bucket",
    "key": "video/20260628/abc123.mp4",
    "accessKeyId": "your-access-key-id",
    "policy": "...",
    "signature": "...",
    "chunkSize": 2097152,
    "isQuickUpload": false
  }
}
```

### 2. 查询分片上传状态

**接口**: `POST /api/video/upload/chunk/status`

**请求参数**:
```json
{
  "md5": "d41d8cd98f00b204e9800998ecf8427e",
  "userId": 1001
}
```

**响应**:
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "uploadedChunks": [0, 1, 2, 5],
    "totalChunks": 10
  }
}
```

### 3. 完成上传

**接口**: `POST /api/video/upload/complete`

**请求参数**:
```json
{
  "md5": "d41d8cd98f00b204e9800998ecf8427e",
  "filename": "test.mp4",
  "fileSize": 10485760,
  "extension": "mp4",
  "userId": 1001,
  "ossKey": "video/20260628/abc123.mp4",
  "totalChunks": 10,
  "partETags": ["etag1", "etag2", "..."]
}
```

**响应**:
```json
{
  "code": 200,
  "message": "success",
  "data": 123
}
```

## 核心流程

### 上传流程

1. **前端预校验** - 文件格式、大小、计算MD5
2. **获取上传凭证** - 后端鉴权、限流、秒传检查、生成临时签名
3. **前端分片直传OSS** - 2MB分片并行上传,不经过后端
4. **查询分片状态** - 断点续传时获取已上传分片
5. **完成上传** - 后端校验分片完整性、合并、创建数据库记录
6. **异步媒体处理** - MQ触发转码、截封面、审核
7. **CDN播放** - 用户通过CDN地址播放视频

### 秒传流程

1. 前端计算文件MD5
2. 请求后端获取上传凭证
3. 后端Redis查询MD5是否存在
4. 存在且状态正常,直接返回已有视频ID和CDN地址
5. 前端无需上传,实现秒传

### 断点续传流程

1. 前端刷新或断网后重新上传
2. 请求后端查询分片状态接口
3. 后端从Redis返回已上传分片索引
4. 前端只上传缺失的分片
5. 全部完成后调用完成接口

## 安全设计

- ✅ **临时签名** - OSS上传凭证有效期10分钟,防止AK/SK泄露
- ✅ **限流防刷** - 每分钟3次、每天20次上传限制
- ✅ **文件校验** - 严格校验文件类型、大小、魔数
- ✅ **内容审核** - 自动审核画面、音频、文本
- ✅ **违规封禁** - 违规视频自动封禁,CDN拦截访问

## 定时任务

- **凌晨2点** - 清理24小时未完成的分片上传记录
- **凌晨3点** - 物理删除7天前标记删除的视频文件
- **周日凌晨4点** - 冷视频归档到低频存储(省70%费用)

## 注意事项

❌ **禁止后端中转视频** - 必须前端直传OSS,否则带宽爆炸  
❌ **禁止写死AK/SK** - 必须使用临时签名凭证  
❌ **禁止只校验后缀** - 必须校验文件魔数和内容  
❌ **禁止同步转码** - 必须使用MQ异步处理  
❌ **禁止本地存储** - 必须使用对象存储+CDN  

## RocketMQ Topic配置

使用前需要在RocketMQ控制台创建以下Topic:

- **Topic名称**: `video-processing-topic`
- **Tag**: `video-processing`
- **消费者组**: `video-processing-consumer-group`  

## RocketMQ Topic配置

使用前需要在RocketMQ控制台创建以下Topic:

- **Topic名称**: `video-processing-topic`
- **Tag**: `video-processing`
- **消费者组**: `video-processing-consumer-group`  

## 性能优化建议

1. **分片大小** - 根据网络情况调整,推荐2-5MB
2. **并发数** - 前端并行上传3-5个分片为宜
3. **CDN缓存** - 热门视频设置长缓存时间
4. **低频存储** - 30天未访问视频自动归档
5. **数据库索引** - MD5、用户ID、状态字段建立索引

## 扩展方向

- 接入云厂商媒体处理服务(转码、截图、审核)
- 实现视频播放接口(多清晰度切换)
- 添加用户权限管理(Spring Security/JWT)
- 实现视频推荐算法
- 添加数据统计分析(播放量、完播率等)

## 许可证

MIT License
