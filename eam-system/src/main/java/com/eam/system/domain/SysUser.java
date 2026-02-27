package com.eam.system.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.eam.common.core.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 用户实体类 - 对应数据库中的 sys_user 表
 *
 * 【实体类（Entity / Domain）的作用】
 * 实体类是数据库表在Java中的映射，表中的每一列对应类中的一个属性。
 * MyBatis Plus通过实体类自动生成SQL语句。
 *
 * 【注解说明】
 * @Data - Lombok注解，自动生成getter/setter/toString/equals/hashCode
 * @EqualsAndHashCode(callSuper = true) - 生成equals/hashCode时包含父类的字段
 * @TableName("sys_user") - MyBatis Plus注解，指定对应的数据库表名
 *   如果不写，默认会将类名转为下划线格式（SysUser → sys_user），但建议显式指定
 * @TableId - 指定主键字段及主键生成策略
 *   IdType.AUTO 表示数据库自增
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_user")
public class SysUser extends BaseEntity {

    /**
     * 用户ID（主键）
     * @TableId 标记这是主键字段
     * IdType.AUTO 表示使用数据库的自增策略
     */
    @TableId(value = "user_id", type = IdType.AUTO)
    private Long userId;

    /** 所属部门ID */
    private Long deptId;

    /** 用户名（登录账号） */
    private String username;

    /** 密码（BCrypt加密存储） */
    private String password;

    /** 用户昵称 */
    private String nickname;

    /** 邮箱 */
    private String email;

    /** 手机号 */
    private String phone;

    /** 性别（0男 1女 2未知） */
    private String sex;

    /** 头像URL */
    private String avatar;

    /** 状态（0正常 1停用） */
    private String status;

    /** 最后登录IP */
    private String loginIp;

    /** 最后登录时间 */
    private java.time.LocalDateTime loginDate;
}
