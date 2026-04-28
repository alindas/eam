package com.eam.system.dto;

import com.eam.common.core.PageQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 位置管理查询/新增/修改 DTO
 *
 * 【位置管理是树形结构】
 * 查询时，如果传入 parentId，会查询该位置下的子位置列表。
 * 如果不传 parentId，默认查询所有顶级位置（parentId=0）。
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class LocationDTO extends PageQuery {

    /** 位置ID（修改时传入） */
    private Long locationId;

    /** 父位置ID（新增/修改时指定父节点，查询时过滤） */
    private Long parentId;

    /** 位置编码 */
    private String locationCode;

    /** 位置名称（查询时模糊搜索） */
    private String locationName;

    /** 位置类型 */
    private String locationType;

    /** 面积 */
    private BigDecimal area;

    /** 可容纳资产数量 */
    private Integer capacity;

    /** 负责人ID */
    private Long managerId;

    /** 负责人姓名 */
    private String managerName;

    /** 显示排序 */
    private Integer sortOrder;

    /** 状态 */
    private String status;

    /** 备注 */
    private String remark;
}
