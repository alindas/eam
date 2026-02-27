package com.eam.system.vo;

import com.eam.system.domain.BaseLocation;
import lombok.Data;

import java.util.List;

/**
 * 位置树形结构 VO
 *
 * 【VO (View Object) 回顾】
 * VO 是专门为前端展示设计的对象。
 * 树形结构的位置数据需要嵌套 children 属性，
 * 这不适合在 Entity 中定义，所以用 VO 来封装。
 *
 * 【树形数据的构建方式】
 * 1. 从数据库查询所有位置记录（平铺列表）
 * 2. 在 Java 中通过 parentId 关系构建树形结构
 * 3. 返回给前端的是嵌套的树形 JSON 数据
 *
 * 【返回给前端的 JSON 结构示例】
 * {
 *   "locationId": 1, "locationName": "一号厂区",
 *   "children": [
 *     {
 *       "locationId": 2, "locationName": "一车间",
 *       "children": [
 *         { "locationId": 4, "locationName": "一号产线", "children": [] }
 *       ]
 *     }
 *   ]
 * }
 */
@Data
public class LocationTreeVO {

    /** 位置ID */
    private Long locationId;

    /** 父位置ID */
    private Long parentId;

    /** 位置编码 */
    private String locationCode;

    /** 位置名称 */
    private String locationName;

    /** 位置类型 */
    private String locationType;

    /** 负责人姓名 */
    private String managerName;

    /** 排序 */
    private Integer sortOrder;

    /** 状态 */
    private String status;

    /**
     * 子位置列表
     *
     * 【树形数据的核心字段】
     * 每个位置节点可以有多个子节点，形成树形层级。
     * 如果 children 为空列表 [] 则是叶子节点（没有下级）。
     */
    private List<LocationTreeVO> children;

    /**
     * 从实体对象构建 VO 的工厂方法
     *
     * 【静态工厂方法模式】
     * 提供一个 static 方法来创建对象，比直接 new + set 更优雅。
     *
     * @param location 位置实体
     * @return 位置树形 VO
     */
    public static LocationTreeVO fromEntity(BaseLocation location) {
        LocationTreeVO vo = new LocationTreeVO();
        vo.setLocationId(location.getLocationId());
        vo.setParentId(location.getParentId());
        vo.setLocationCode(location.getLocationCode());
        vo.setLocationName(location.getLocationName());
        vo.setLocationType(location.getLocationType());
        vo.setManagerName(location.getManagerName());
        vo.setSortOrder(location.getSortOrder());
        vo.setStatus(location.getStatus());
        return vo;
    }
}
