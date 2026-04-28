package com.eam.system.service;

import com.eam.common.core.PageResult;
import com.eam.system.domain.MaintainKnowledge;
import com.eam.system.dto.MaintainKnowledgeDTO;

import java.util.List;

/**
 * 维修知识库 Service 接口
 *
 * 【知识库的交互功能】
 * 除了基础 CRUD 外，还有：
 * - 搜索功能：支持关键词跨字段搜索
 * - 浏览量统计：每次查看详情时 viewCount + 1
 * - 点赞功能：用户点赞 likeCount + 1
 */
public interface IMaintainKnowledgeService {

    /**
     * 分页查询知识库
     *
     * @param dto 查询条件（支持 keyword 全文搜索）
     * @return 分页结果
     */
    PageResult<MaintainKnowledge> selectKnowledgePage(MaintainKnowledgeDTO dto);

    /**
     * 根据ID查询知识详情（同时增加浏览量）
     *
     * @param knowledgeId 知识ID
     * @return 知识详情
     */
    MaintainKnowledge selectKnowledgeById(Long knowledgeId);

    /**
     * 新增知识
     *
     * @param dto 知识信息
     */
    void addKnowledge(MaintainKnowledgeDTO dto);

    /**
     * 修改知识
     *
     * @param dto 知识信息
     */
    void updateKnowledge(MaintainKnowledgeDTO dto);

    /**
     * 删除知识
     *
     * @param knowledgeId 知识ID
     */
    void deleteKnowledge(Long knowledgeId);

    /**
     * 批量删除知识
     *
     * @param knowledgeIds ID列表
     */
    void deleteKnowledgeByIds(List<Long> knowledgeIds);

    /**
     * 点赞知识
     *
     * @param knowledgeId 知识ID
     */
    void likeKnowledge(Long knowledgeId);
}
