package com.vkb.video.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.vkb.common.exception.BizException;
import com.vkb.video.dto.VideoDTO;
import com.vkb.video.dto.VideoUploadDTO;
import com.vkb.video.entity.Video;
import com.vkb.video.mapper.VideoMapper;
import com.vkb.video.service.VideoService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class VideoServiceImpl implements VideoService {

    private final VideoMapper videoMapper;

    @Override
    public VideoDTO getUploadToken(VideoUploadDTO dto, Long userId) {
        Video video = new Video();
        video.setUserId(userId);
        video.setTitle(dto.getTitle());
        video.setDescription(dto.getDescription());
        video.setFileSize(dto.getFileSize());
        video.setStatus(0); // 待上传
        videoMapper.insert(video);

        log.info("创建视频记录成功: videoId={}, userId={}", video.getId(), userId);

        return toDTO(video);
    }

    @Override
    @Transactional
    public VideoDTO confirmUpload(Long videoId, String videoUrl, String coverUrl) {
        Video video = videoMapper.selectById(videoId);
        if (video == null) {
            throw BizException.notFound("视频不存在");
        }

        video.setVideoUrl(videoUrl);
        video.setCoverUrl(coverUrl);
        video.setStatus(1); // 已上传待处理
        videoMapper.updateById(video);

        log.info("视频上传确认成功: videoId={}, url={}", videoId, videoUrl);

        return toDTO(video);
    }

    @Override
    public Page<Video> getUserVideos(Long userId, int page, int pageSize) {
        Page<Video> pageParam = new Page<>(page, pageSize);
        LambdaQueryWrapper<Video> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Video::getUserId, userId)
               .orderByDesc(Video::getCreateTime);

        return videoMapper.selectPage(pageParam, wrapper);
    }

    @Override
    public VideoDTO getVideoDetail(Long videoId) {
        Video video = videoMapper.selectById(videoId);
        if (video == null) {
            throw BizException.notFound("视频不存在");
        }
        return toDTO(video);
    }

    @Override
    @Transactional
    public void deleteVideo(Long videoId, Long userId) {
        Video video = videoMapper.selectById(videoId);
        if (video == null) {
            throw BizException.notFound("视频不存在");
        }
        if (!video.getUserId().equals(userId)) {
            throw BizException.forbidden("无权删除此视频");
        }

        videoMapper.deleteById(videoId);
        log.info("视频删除成功: videoId={}, userId={}", videoId, userId);
    }

    @Override
    public void updateVideoStatus(Long videoId, Integer status) {
        Video video = new Video();
        video.setId(videoId);
        video.setStatus(status);
        videoMapper.updateById(video);
        log.info("视频状态更新: videoId={}, status={}", videoId, status);
    }

    private VideoDTO toDTO(Video video) {
        return VideoDTO.builder()
                .id(video.getId())
                .userId(video.getUserId())
                .title(video.getTitle())
                .description(video.getDescription())
                .coverUrl(video.getCoverUrl())
                .videoUrl(video.getVideoUrl())
                .duration(video.getDuration())
                .fileSize(video.getFileSize())
                .status(video.getStatus())
                .createTime(video.getCreateTime() != null ? video.getCreateTime().toString() : null)
                .build();
    }
}
