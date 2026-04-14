package com.vkb.knowledge.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.vkb.common.exception.BizException;
import com.vkb.knowledge.dto.KnowledgeBaseDTO;
import com.vkb.knowledge.dto.KnowledgeItemDTO;
import com.vkb.knowledge.entity.KnowledgeBase;
import com.vkb.knowledge.entity.KnowledgeItem;
import com.vkb.knowledge.mapper.KnowledgeBaseMapper;
import com.vkb.knowledge.mapper.KnowledgeItemMapper;
import com.vkb.knowledge.service.KnowledgeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class KnowledgeServiceImpl implements KnowledgeService {

    private final KnowledgeBaseMapper kbMapper;
    private final KnowledgeItemMapper itemMapper;

    @Override
    @Transactional
    public KnowledgeBaseDTO createKnowledgeBase(KnowledgeBaseDTO dto, Long userId) {
        KnowledgeBase kb = new KnowledgeBase();
        kb.setUserId(userId);
        kb.setName(dto.getName());
        kb.setDescription(dto.getDescription());
        kb.setParentId(dto.getParentId() != null ? dto.getParentId() : 0L);
        kb.setIcon(dto.getIcon());
        kb.setColor(dto.getColor());
        kb.setItemCount(0);

        kbMapper.insert(kb);
        log.info("创建知识库: kbId={}, userId={}, name={}", kb.getId(), userId, dto.getName());

        return toDTO(kb);
    }

    @Override
    public List<KnowledgeBaseDTO> getUserKnowledgeBases(Long userId) {
        LambdaQueryWrapper<KnowledgeBase> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(KnowledgeBase::getUserId, userId)
               .orderByDesc(KnowledgeBase::getCreateTime);

        List<KnowledgeBase> kbList = kbMapper.selectList(wrapper);
        return kbList.stream().map(this::toDTO).collect(Collectors.toList());
    }

    @Override
    public KnowledgeBaseDTO getKnowledgeBaseDetail(Long kbId) {
        KnowledgeBase kb = kbMapper.selectById(kbId);
        if (kb == null) {
            throw BizException.notFound("知识库不存在");
        }
        return toDTO(kb);
    }

    @Override
    @Transactional
    public KnowledgeBaseDTO updateKnowledgeBase(Long kbId, KnowledgeBaseDTO dto, Long userId) {
        KnowledgeBase kb = kbMapper.selectById(kbId);
        if (kb == null) {
            throw BizException.notFound("知识库不存在");
        }
        if (!kb.getUserId().equals(userId)) {
            throw BizException.forbidden("无权修改此知识库");
        }

        kb.setName(dto.getName());
        kb.setDescription(dto.getDescription());
        kb.setIcon(dto.getIcon());
        kb.setColor(dto.getColor());

        kbMapper.updateById(kb);
        log.info("更新知识库: kbId={}", kbId);

        return toDTO(kb);
    }

    @Override
    @Transactional
    public void deleteKnowledgeBase(Long kbId, Long userId) {
        KnowledgeBase kb = kbMapper.selectById(kbId);
        if (kb == null) {
            throw BizException.notFound("知识库不存在");
        }
        if (!kb.getUserId().equals(userId)) {
            throw BizException.forbidden("无权删除此知识库");
        }

        // 删除知识库下的所有条目
        itemMapper.delete(new LambdaQueryWrapper<KnowledgeItem>().eq(KnowledgeItem::getKbId, kbId));

        // 删除知识库
        kbMapper.deleteById(kbId);
        log.info("删除知识库: kbId={}", kbId);
    }

    @Override
    @Transactional
    public KnowledgeItemDTO addKnowledgeItem(Long kbId, KnowledgeItemDTO dto, Long userId) {
        KnowledgeBase kb = kbMapper.selectById(kbId);
        if (kb == null) {
            throw BizException.notFound("知识库不存在");
        }
        if (!kb.getUserId().equals(userId)) {
            throw BizException.forbidden("无权添加到此知识库");
        }

        KnowledgeItem item = new KnowledgeItem();
        item.setKbId(kbId);
        item.setVideoId(dto.getVideoId());
        item.setTitle(dto.getTitle());
        item.setContent(dto.getContent());
        item.setItemType(dto.getItemType());
        item.setSource(dto.getSource() != null ? dto.getSource() : "manual");

        itemMapper.insert(item);

        // 更新知识库条目数量
        kb.setItemCount(kb.getItemCount() + 1);
        kbMapper.updateById(kb);

        log.info("添加知识条目: itemId={}, kbId={}", item.getId(), kbId);

        return toItemDTO(item);
    }

    @Override
    public Page<KnowledgeItem> getKnowledgeItems(Long kbId, int page, int pageSize) {
        Page<KnowledgeItem> pageParam = new Page<>(page, pageSize);
        LambdaQueryWrapper<KnowledgeItem> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(KnowledgeItem::getKbId, kbId)
               .orderByDesc(KnowledgeItem::getCreateTime);

        return itemMapper.selectPage(pageParam, wrapper);
    }

    @Override
    @Transactional
    public void deleteKnowledgeItem(Long itemId, Long userId) {
        KnowledgeItem item = itemMapper.selectById(itemId);
        if (item == null) {
            throw BizException.notFound("知识条目不存在");
        }

        KnowledgeBase kb = kbMapper.selectById(item.getKbId());
        if (kb == null || !kb.getUserId().equals(userId)) {
            throw BizException.forbidden("无权删除此条目");
        }

        itemMapper.deleteById(itemId);

        // 更新知识库条目数量
        kb.setItemCount(Math.max(0, kb.getItemCount() - 1));
        kbMapper.updateById(kb);

        log.info("删除知识条目: itemId={}", itemId);
    }

    @Override
    public Page<KnowledgeItem> search(String keyword, Long userId, int page, int pageSize) {
        // TODO: 使用 Elasticsearch 全文搜索
        // 暂时使用 MySQL LIKE 模糊搜索作为降级方案
        Page<KnowledgeItem> pageParam = new Page<>(page, pageSize);
        LambdaQueryWrapper<KnowledgeItem> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(KnowledgeItem::getKbId, userId) // 临时用 userId 替代，实际需要根据 kb 查用户
               .like(KnowledgeItem::getTitle, keyword)
               .or()
               .like(KnowledgeItem::getContent, keyword)
               .orderByDesc(KnowledgeItem::getCreateTime);

        return itemMapper.selectPage(pageParam, wrapper);
    }

    private KnowledgeBaseDTO toDTO(KnowledgeBase kb) {
        return KnowledgeBaseDTO.builder()
                .id(kb.getId())
                .userId(kb.getUserId())
                .name(kb.getName())
                .description(kb.getDescription())
                .parentId(kb.getParentId())
                .icon(kb.getIcon())
                .color(kb.getColor())
                .itemCount(kb.getItemCount())
                .createTime(kb.getCreateTime() != null ? kb.getCreateTime().toString() : null)
                .build();
    }

    private KnowledgeItemDTO toItemDTO(KnowledgeItem item) {
        return KnowledgeItemDTO.builder()
                .id(item.getId())
                .kbId(item.getKbId())
                .videoId(item.getVideoId())
                .title(item.getTitle())
                .content(item.getContent())
                .itemType(item.getItemType())
                .source(item.getSource())
                .createTime(item.getCreateTime() != null ? item.getCreateTime().toString() : null)
                .build();
    }
}
