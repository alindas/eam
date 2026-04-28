package com.eam.system.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.eam.common.core.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 维修知识库实体类 - 对应数据库中的 maintain_knowledge 表
 *
 * 【维修知识库的价值】
 * 在企业设备管理中，维修经验是极其宝贵的"隐性知识"。
 * 如果经验丰富的老师傅离职，这些知识就流失了。
 * 知识库的作用：
 * 1. 将维修经验显性化、文档化
 * 2. 新手遇到故障可以快速查阅已有解决方案
 * 3. 积累案例后可做故障分析和预防决策
 *
 * 【知识库的使用场景】
 * - 维修人员接到维修工单时，先搜索知识库看有没有类似案例
 * - 维修完成后，将新的经验录入知识库
 * - 管理人员定期审核和整理知识库内容
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("maintain_knowledge")
public class MaintainKnowledge extends BaseEntity {

    /** 知识ID（主键，自增） */
    @TableId(value = "knowledge_id", type = IdType.AUTO)
    private Long knowledgeId;

    /** 标题 */
    private String title;

    /** 故障类型（关联字典 fault_type） */
    private String faultType;

    /** 适用资产类别（关联字典 asset_category） */
    private String assetCategory;

    /** 故障现象描述（用户看到了什么异常表现） */
    private String faultSymptom;

    /** 故障原因分析（为什么会出现这个故障） */
    private String faultCause;

    /** 解决方案（详细的维修步骤） */
    private String solution;

    /** 预防措施（如何避免同类故障再次发生） */
    private String prevention;

    /** 所需备件（逗号分隔的备件编码，如"SP-0001,SP-0003"） */
    private String spareParts;

    /**
     * 难度等级（1简单 2一般 3复杂 4专家级）
     * 帮助判断是否需要高级技术人员处理
     */
    private String difficulty;

    /** 查看次数（用于统计热门知识） */
    private Integer viewCount;

    /** 点赞次数（用于衡量知识质量） */
    private Integer likeCount;

    /** 状态（0已发布 1草稿） */
    private String status;
}
