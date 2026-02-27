package com.eam.system.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.eam.common.core.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 系统配置实体类 - 对应 sys_config 表
 *
 * 【系统配置的作用】
 * 将一些可能变化的系统参数存储在数据库中，
 * 不需要修改代码就能调整系统行为。
 *
 * 例如：
 * - 分页默认大小：10
 * - 文件上传大小限制：10MB
 * - 文件存储方式：本地/OSS
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_config")
public class SysConfig extends BaseEntity {

    @TableId(value = "config_id", type = IdType.AUTO)
    private Long configId;

    /** 配置名称（中文描述） */
    private String configName;

    /** 配置键名（英文标识，唯一） */
    private String configKey;

    /** 配置值 */
    private String configValue;

    /** 是否内置（Y内置 N自定义） */
    private String configType;
}
