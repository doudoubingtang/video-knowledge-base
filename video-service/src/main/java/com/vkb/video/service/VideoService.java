package com.vkb.video.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.vkb.video.dto.VideoDTO;
import com.vkb.video.dto.VideoUploadDTO;
import com.vkb.video.entity.Video;

public interface VideoService {

    /**
     * 上传视频（获取上传凭证）
     */
    VideoDTO getUploadToken(VideoUploadDTO dto, Long userId);

    /**
     * 确认视频上传完成
     */
    VideoDTO confirmUpload(Long videoId, String videoUrl, String coverUrl);

    /**
     * 分页查询用户视频列表
     */
    Page<Video> getUserVideos(Long userId, int page, int pageSize);

    /**
     * 获取视频详情
     */
    VideoDTO getVideoDetail(Long videoId);

    /**
     * 删除视频
     */
    void deleteVideo(Long videoId, Long userId);

    /**
     * 更新视频状态
     */
    void updateVideoStatus(Long videoId, Integer status);
}
