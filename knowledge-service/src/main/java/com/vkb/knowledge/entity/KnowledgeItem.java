package com.vkb.knowledge.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("knowledge_item")
public class KnowledgeItem implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long kbId;

    private Long videoId;

    private String title;

    private String content;

    private Integer itemType;

    private String source;

    private String metadata;

    private String embeddingVector;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
