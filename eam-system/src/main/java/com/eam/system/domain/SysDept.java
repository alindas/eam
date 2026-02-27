package com.eam.system.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.eam.common.core.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 部门实体类 - 对应 sys_dept 表
 *
 * 【树形结构设计】
 * 部门是树形结构（如公司→部门→组），通过 parent_id 实现：
 * - parent_id = 0 表示顶级部门（根节点）
 * - parent_id = 1 表示父部门ID为1的子部门
 *
 * 这种设计叫"邻接表模型"（Adjacency List Model），
 * 是关系型数据库中实现树形结构最常用的方式。
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_dept")
public class SysDept extends BaseEntity {

    @TableId(value = "dept_id", type = IdType.AUTO)
    private Long deptId;

    /** 父部门ID（0表示顶级部门） */
    private Long parentId;

    /** 部门名称 */
    private String deptName;

    /** 部门负责人 */
    private String leader;

    /** 联系电话 */
    private String phone;

    /** 邮箱 */
    private String email;

    /** 显示顺序 */
    private Integer orderNum;

    /** 状态（0正常 1停用） */
    private String status;
}
