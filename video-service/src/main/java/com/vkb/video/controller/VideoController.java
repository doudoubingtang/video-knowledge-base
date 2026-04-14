package com.vkb.video.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.vkb.common.util.Result;
import com.vkb.video.dto.VideoDTO;
import com.vkb.video.dto.VideoUploadDTO;
import com.vkb.video.entity.Video;
import com.vkb.video.service.VideoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/video")
@RequiredArgsConstructor
@Tag(name = "视频接口")
public class VideoController {

    private final VideoService videoService;

    @PostMapping("/upload")
    @Operation(summary = "获取视频上传凭证")
    public Result<VideoDTO> getUploadToken(@RequestBody VideoUploadDTO dto,
                                            @RequestHeader("X-User-Id") Long userId) {
        return Result.success(videoService.getUploadToken(dto, userId));
    }

    @PostMapping("/confirm")
    @Operation(summary = "确认视频上传完成")
    public Result<VideoDTO> confirmUpload(@RequestParam Long videoId,
                                          @RequestParam String videoUrl,
                                          @RequestParam(required = false) String coverUrl) {
        return Result.success(videoService.confirmUpload(videoId, videoUrl, coverUrl));
    }

    @GetMapping("/list")
    @Operation(summary = "获取用户视频列表")
    public Result<Page<Video>> getUserVideos(@RequestHeader("X-User-Id") Long userId,
                                             @RequestParam(defaultValue = "1") int page,
                                             @RequestParam(defaultValue = "10") int pageSize) {
        return Result.success(videoService.getUserVideos(userId, page, pageSize));
    }

    @GetMapping("/{id}")
    @Operation(summary = "获取视频详情")
    public Result<VideoDTO> getVideoDetail(@PathVariable Long id) {
        return Result.success(videoService.getVideoDetail(id));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除视频")
    public Result<Void> deleteVideo(@PathVariable Long id,
                                    @RequestHeader("X-User-Id") Long userId) {
        videoService.deleteVideo(id, userId);
        return Result.success();
    }
}
