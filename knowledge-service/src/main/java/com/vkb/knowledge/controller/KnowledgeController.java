package com.vkb.knowledge.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.vkb.common.util.Result;
import com.vkb.knowledge.dto.KnowledgeBaseDTO;
import com.vkb.knowledge.dto.KnowledgeItemDTO;
import com.vkb.knowledge.entity.KnowledgeItem;
import com.vkb.knowledge.service.KnowledgeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/knowledge")
@RequiredArgsConstructor
@Tag(name = "知识库接口")
public class KnowledgeController {

    private final KnowledgeService knowledgeService;

    @PostMapping("/create")
    @Operation(summary = "创建知识库")
    public Result<KnowledgeBaseDTO> create(@RequestBody KnowledgeBaseDTO dto,
                                           @RequestHeader("X-User-Id") Long userId) {
        return Result.success(knowledgeService.createKnowledgeBase(dto, userId));
    }

    @GetMapping("/list")
    @Operation(summary = "获取用户知识库列表")
    public Result<List<KnowledgeBaseDTO>> getUserKnowledgeBases(@RequestHeader("X-User-Id") Long userId) {
        return Result.success(knowledgeService.getUserKnowledgeBases(userId));
    }

    @GetMapping("/{kbId}")
    @Operation(summary = "获取知识库详情")
    public Result<KnowledgeBaseDTO> getKnowledgeBaseDetail(@PathVariable Long kbId) {
        return Result.success(knowledgeService.getKnowledgeBaseDetail(kbId));
    }

    @PutMapping("/{kbId}")
    @Operation(summary = "更新知识库")
    public Result<KnowledgeBaseDTO> updateKnowledgeBase(@PathVariable Long kbId,
                                                         @RequestBody KnowledgeBaseDTO dto,
                                                         @RequestHeader("X-User-Id") Long userId) {
        return Result.success(knowledgeService.updateKnowledgeBase(kbId, dto, userId));
    }

    @DeleteMapping("/{kbId}")
    @Operation(summary = "删除知识库")
    public Result<Void> deleteKnowledgeBase(@PathVariable Long kbId,
                                             @RequestHeader("X-User-Id") Long userId) {
        knowledgeService.deleteKnowledgeBase(kbId, userId);
        return Result.success();
    }

    @PostMapping("/{kbId}/item")
    @Operation(summary = "添加知识条目")
    public Result<KnowledgeItemDTO> addItem(@PathVariable Long kbId,
                                            @RequestBody KnowledgeItemDTO dto,
                                            @RequestHeader("X-User-Id") Long userId) {
        return Result.success(knowledgeService.addKnowledgeItem(kbId, dto, userId));
    }

    @GetMapping("/{kbId}/items")
    @Operation(summary = "获取知识库条目列表")
    public Result<Page<KnowledgeItem>> getItems(@PathVariable Long kbId,
                                                 @RequestParam(defaultValue = "1") int page,
                                                 @RequestParam(defaultValue = "10") int pageSize) {
        return Result.success(knowledgeService.getKnowledgeItems(kbId, page, pageSize));
    }

    @DeleteMapping("/item/{itemId}")
    @Operation(summary = "删除知识条目")
    public Result<Void> deleteItem(@PathVariable Long itemId,
                                    @RequestHeader("X-User-Id") Long userId) {
        knowledgeService.deleteKnowledgeItem(itemId, userId);
        return Result.success();
    }

    @GetMapping("/search")
    @Operation(summary = "全文搜索")
    public Result<Page<KnowledgeItem>> search(@RequestParam String keyword,
                                               @RequestHeader("X-User-Id") Long userId,
                                               @RequestParam(defaultValue = "1") int page,
                                               @RequestParam(defaultValue = "10") int pageSize) {
        return Result.success(knowledgeService.search(keyword, userId, page, pageSize));
    }
}
