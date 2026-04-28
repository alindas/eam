package com.eam.system.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.eam.common.core.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 员工实体类 - 对应 sys_employee 表
 *
 * 【员工 vs 用户 的区别】
 * - 用户（sys_user）：能登录系统的账号，用于身份认证
 * - 员工（sys_employee）：企业中的真实人员，不一定有系统账号
 *
 * 例如：维修工人可能没有系统账号，但需要记录他的信息和技能标签
 * user_id 字段用于关联系统用户（可为空）
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_employee")
public class SysEmployee extends BaseEntity {

    @TableId(value = "employee_id", type = IdType.AUTO)
    private Long employeeId;

    /** 关联的用户ID（可为空） */
    private Long userId;

    /** 所属部门ID */
    private Long deptId;

    /** 员工姓名 */
    private String empName;

    /** 工号 */
    private String empCode;

    /** 岗位 */
    private String position;

    /** 联系电话 */
    private String phone;

    /** 邮箱 */
    private String email;

    /** 技能标签（逗号分隔，如：电工,机修,焊工） */
    private String skillTags;

    /** 状态（0在职 1离职） */
    private String status;
}
