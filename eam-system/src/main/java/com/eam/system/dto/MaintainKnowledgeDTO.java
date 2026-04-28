package com.eam.system.dto;

import com.eam.common.core.PageQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 维修知识库查询/新增/修改 DTO
 *
 * 【知识库的搜索方式】
 * 维修人员在遇到故障时，可以通过以下条件搜索知识库：
 * 1. 关键词搜索（标题、故障现象、解决方案中的关键词）
 * 2. 故障类型筛选
 * 3. 资产类别筛选
 * 4. 难度等级筛选
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class MaintainKnowledgeDTO extends PageQuery {

    /** 知识ID（修改时传入） */
    private Long knowledgeId;

    /** 标题（查询时模糊搜索） */
    private String title;

    /** 故障类型（查询条件） */
    private String faultType;

    /** 适用资产类别（查询条件） */
    private String assetCategory;

    /** 故障现象描述 */
    private String faultSymptom;

    /** 故障原因分析 */
    private String faultCause;

    /** 解决方案 */
    private String solution;

    /** 预防措施 */
    private String prevention;

    /** 所需备件 */
    private String spareParts;

    /** 难度等级（查询条件） */
    private String difficulty;

    /** 状态（查询条件：0已发布 1草稿） */
    private String status;

    /** 备注 */
    private String remark;

    /**
     * 关键词搜索
     *
     * 【额外搜索字段】
     * 这个字段不对应任何数据库列，用于全文模糊搜索。
     * 会同时匹配 title、faultSymptom、solution 等多个字段。
     */
    private String keyword;
}
