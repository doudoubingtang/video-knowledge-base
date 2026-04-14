package com.vkb.ai.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AnalyzeResultDTO {

    private Long videoId;

    private String summary;

    private List<String> tags;

    private List<String> keywords;

    private List<ChapterDTO> chapters;

    private MindmapDTO mindmap;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ChapterDTO {
        private Integer time;
        private String title;
        private String description;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class MindmapDTO {
        private String root;
        private List<MindmapNode> children;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class MindmapNode {
        private String topic;
        private List<MindmapNode> children;
    }
}
