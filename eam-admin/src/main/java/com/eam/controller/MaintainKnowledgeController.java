package com.eam.controller;

import com.eam.common.annotation.Log;
import com.eam.common.constant.Constants;
import com.eam.common.core.PageResult;
import com.eam.common.core.Result;
import com.eam.system.domain.MaintainKnowledge;
import com.eam.system.dto.MaintainKnowledgeDTO;
import com.eam.system.service.IMaintainKnowledgeService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 维修知识库控制器
 *
 * 【知识库的交互设计】
 * 知识库支持以下交互：
 * 1. 搜索查询（关键词跨字段搜索）
 * 2. 查看详情（自动增加浏览量）
 * 3. 点赞（likeCount + 1）
 * 4. CRUD 管理
 *
 * 【API路径】
 * /api/maintain/knowledge/xxx
 */
@RestController
@RequestMapping("/maintain/knowledge")
@RequiredArgsConstructor
public class MaintainKnowledgeController {

    private final IMaintainKnowledgeService knowledgeService;

    /**
     * 分页查询知识库
     * GET /api/maintain/knowledge/list
     *
     * 支持的查询参数：
     * - keyword：全文搜索（在标题、故障现象、解决方案中搜索）
     * - faultType：故障类型过滤
     * - assetCategory：资产类别过滤
     * - difficulty：难度等级过滤
     */
    @GetMapping("/list")
    @PreAuthorize("hasAuthority('maintain:knowledge:list')")
    public Result<PageResult<MaintainKnowledge>> list(MaintainKnowledgeDTO dto) {
        PageResult<MaintainKnowledge> pageResult = knowledgeService.selectKnowledgePage(dto);
        return Result.success(pageResult);
    }

    /**
     * 查看知识详情
     * GET /api/maintain/knowledge/{knowledgeId}
     *
     * 每次查看详情会自动增加浏览量（viewCount + 1）
     */
    @GetMapping("/{knowledgeId}")
    @PreAuthorize("hasAuthority('maintain:knowledge:query')")
    public Result<MaintainKnowledge> getById(@PathVariable Long knowledgeId) {
        MaintainKnowledge knowledge = knowledgeService.selectKnowledgeById(knowledgeId);
        return Result.success(knowledge);
    }

    /**
     * 新增知识
     * POST /api/maintain/knowledge
     */
    @PostMapping
    @PreAuthorize("hasAuthority('maintain:knowledge:add')")
    @Log(title = "维修知识库", businessType = Constants.BUSINESS_TYPE_INSERT)
    public Result<Void> add(@RequestBody MaintainKnowledgeDTO dto) {
        knowledgeService.addKnowledge(dto);
        return Result.successMsg("新增知识成功");
    }

    /**
     * 修改知识
     * PUT /api/maintain/knowledge
     */
    @PutMapping
    @PreAuthorize("hasAuthority('maintain:knowledge:edit')")
    @Log(title = "维修知识库", businessType = Constants.BUSINESS_TYPE_UPDATE)
    public Result<Void> edit(@RequestBody MaintainKnowledgeDTO dto) {
        knowledgeService.updateKnowledge(dto);
        return Result.successMsg("修改知识成功");
    }

    /**
     * 删除知识
     * DELETE /api/maintain/knowledge/{knowledgeId}
     */
    @DeleteMapping("/{knowledgeId}")
    @PreAuthorize("hasAuthority('maintain:knowledge:remove')")
    @Log(title = "维修知识库", businessType = Constants.BUSINESS_TYPE_DELETE)
    public Result<Void> remove(@PathVariable Long knowledgeId) {
        knowledgeService.deleteKnowledge(knowledgeId);
        return Result.successMsg("删除知识成功");
    }

    /**
     * 批量删除知识
     * DELETE /api/maintain/knowledge/batch/{knowledgeIds}
     */
    @DeleteMapping("/batch/{knowledgeIds}")
    @PreAuthorize("hasAuthority('maintain:knowledge:remove')")
    @Log(title = "维修知识库", businessType = Constants.BUSINESS_TYPE_DELETE)
    public Result<Void> batchRemove(@PathVariable String knowledgeIds) {
        List<Long> idList = Arrays.stream(knowledgeIds.split(","))
                .map(Long::parseLong)
                .collect(Collectors.toList());
        knowledgeService.deleteKnowledgeByIds(idList);
        return Result.successMsg("批量删除成功");
    }

    /**
     * 点赞知识
     * POST /api/maintain/knowledge/like/{knowledgeId}
     *
     * 【点赞接口设计】
     * 使用 POST 方法（因为会修改服务器数据）
     * 路径中包含 /like/ 前缀，语义清晰
     */
    @PostMapping("/like/{knowledgeId}")
    @PreAuthorize("hasAuthority('maintain:knowledge:query')")
    public Result<Void> like(@PathVariable Long knowledgeId) {
        knowledgeService.likeKnowledge(knowledgeId);
        return Result.successMsg("点赞成功");
    }
}
