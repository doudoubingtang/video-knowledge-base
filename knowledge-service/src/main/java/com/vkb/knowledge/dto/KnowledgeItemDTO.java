package com.vkb.knowledge.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class KnowledgeItemDTO {

    private Long id;

    private Long kbId;

    private Long videoId;

    private String title;

    private String content;

    private Integer itemType;

    private String source;

    private String createTime;
}
