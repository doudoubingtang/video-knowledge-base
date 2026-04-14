package com.vkb.video.dto;

import lombok.Data;

@Data
public class VideoUploadDTO {
    private String title;
    private String description;
    private String fileName;
    private Long fileSize;
    private String contentType;
}
