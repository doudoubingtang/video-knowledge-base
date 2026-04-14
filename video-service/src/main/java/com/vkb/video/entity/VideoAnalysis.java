package com.vkb.video.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("video_analysis")
public class VideoAnalysis implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long videoId;

    private String transcript;

    private String aiSummary;

    private String aiKeywords;

    private String aiTags;

    private String aiChapters;

    private String mindmapData;

    private Integer analysisStatus;

    private LocalDateTime analysisTime;

    private String errorMessage;
}
