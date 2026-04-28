package com.eam.system.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.eam.common.core.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 位置/存放地点实体类 - 对应数据库中的 base_location 表
 *
 * 【树形结构说明】
 * 位置管理采用"自关联"树形结构，通过 parentId 字段表达层级关系：
 *   厂区 (parentId=0)
 *     └─ 车间 (parentId=厂区ID)
 *         └─ 产线 (parentId=车间ID)
 *             └─ 工位 (parentId=产线ID)
 *
 * 【自关联树形结构的实现方式】
 * 1. 数据库中：parent_id 字段指向同表中的另一条记录
 * 2. Java中：可以用 List<BaseLocation> children 属性构建树形数据
 * 3. 前端中：使用树形组件（如 el-tree）渲染层级数据
 *
 * 这种设计模式在"部门管理"、"菜单管理"中也有使用，是非常经典的设计。
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("base_location")
public class BaseLocation extends BaseEntity {

    /** 位置ID（主键，自增） */
    @TableId(value = "location_id", type = IdType.AUTO)
    private Long locationId;

    /**
     * 父位置ID
     *
     * 【树形结构的关键字段】
     * - 值为0表示顶级节点（没有父节点）
     * - 值为其他位置的ID表示该位置是其子节点
     * 例如：一号厂区(id=100, parentId=0) → 一车间(id=101, parentId=100)
     */
    private Long parentId;

    /** 位置编码（唯一，如 LOC-A01-B02） */
    private String locationCode;

    /** 位置名称 */
    private String locationName;

    /** 位置类型（1厂区 2车间 3产线 4工位 5仓库） */
    private String locationType;

    /** 面积（平方米） */
    private BigDecimal area;

    /** 可容纳资产数量 */
    private Integer capacity;

    /** 负责人ID（关联sys_employee） */
    private Long managerId;

    /** 负责人姓名（冗余字段，避免频繁关联查询） */
    private String managerName;

    /** 显示排序（数字越小越靠前） */
    private Integer sortOrder;

    /** 状态（0正常 1停用） */
    private String status;
}
