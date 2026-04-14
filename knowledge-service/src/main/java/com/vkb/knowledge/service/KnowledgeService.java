package com.vkb.knowledge.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.vkb.knowledge.dto.KnowledgeBaseDTO;
import com.vkb.knowledge.dto.KnowledgeItemDTO;
import com.vkb.knowledge.entity.KnowledgeBase;
import com.vkb.knowledge.entity.KnowledgeItem;

import java.util.List;

public interface KnowledgeService {

    /**
     * 创建知识库
     */
    KnowledgeBaseDTO createKnowledgeBase(KnowledgeBaseDTO dto, Long userId);

    /**
     * 获取用户知识库列表
     */
    List<KnowledgeBaseDTO> getUserKnowledgeBases(Long userId);

    /**
     * 获取知识库详情
     */
    KnowledgeBaseDTO getKnowledgeBaseDetail(Long kbId);

    /**
     * 更新知识库
     */
    KnowledgeBaseDTO updateKnowledgeBase(Long kbId, KnowledgeBaseDTO dto, Long userId);

    /**
     * 删除知识库
     */
    void deleteKnowledgeBase(Long kbId, Long userId);

    /**
     * 添加知识条目
     */
    KnowledgeItemDTO addKnowledgeItem(Long kbId, KnowledgeItemDTO dto, Long userId);

    /**
     * 获取知识库条目列表
     */
    Page<KnowledgeItem> getKnowledgeItems(Long kbId, int page, int pageSize);

    /**
     * 删除知识条目
     */
    void deleteKnowledgeItem(Long itemId, Long userId);

    /**
     * 全文搜索
     */
    Page<KnowledgeItem> search(String keyword, Long userId, int page, int pageSize);
}
