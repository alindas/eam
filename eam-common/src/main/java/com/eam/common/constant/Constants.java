package com.eam.common.constant;

/**
 * 系统常量定义
 *
 * 【为什么需要常量类？】
 * 在代码中直接写数字或字符串（称为"魔法值"）是不好的实践，例如：
 * if (status == 0) { ... }  // 0代表什么？阅读代码的人不清楚
 *
 * 使用常量后：
 * if (status == Constants.STATUS_NORMAL) { ... }  // 一目了然
 *
 * 好处：
 * 1. 代码可读性好
 * 2. 修改时只需改一处
 * 3. IDE可以查找所有引用
 */
public class Constants {

    /**
     * 【private构造方法】
     * 工具类/常量类不需要被实例化（new Constants()没有意义），
     * 所以将构造方法设为private，防止误用
     */
    private Constants() {
    }

    // ==================== 通用状态 ====================

    /** 正常状态 */
    public static final String STATUS_NORMAL = "0";

    /** 停用状态 */
    public static final String STATUS_DISABLE = "1";

    // ==================== 删除标志 ====================

    /** 存在（未删除） */
    public static final String DEL_FLAG_EXIST = "0";

    /** 已删除 */
    public static final String DEL_FLAG_DELETED = "1";

    // ==================== 菜单类型 ====================

    /** 目录（一级菜单/菜单分组） */
    public static final String MENU_TYPE_DIR = "M";

    /** 菜单（可点击的页面） */
    public static final String MENU_TYPE_MENU = "C";

    /** 按钮（页面上的操作按钮权限） */
    public static final String MENU_TYPE_BUTTON = "F";

    // ==================== 用户相关 ====================

    /** 超级管理员的用户ID */
    public static final Long SUPER_ADMIN_ID = 1L;

    /** 超级管理员的角色Key */
    public static final String SUPER_ADMIN_ROLE_KEY = "admin";

    // ==================== 业务操作类型 ====================

    /** 查询操作 */
    public static final int BUSINESS_TYPE_QUERY = 0;

    /** 新增操作 */
    public static final int BUSINESS_TYPE_INSERT = 1;

    /** 修改操作 */
    public static final int BUSINESS_TYPE_UPDATE = 2;

    /** 删除操作 */
    public static final int BUSINESS_TYPE_DELETE = 3;

    /** 导出操作 */
    public static final int BUSINESS_TYPE_EXPORT = 4;

    /** 其他操作（如审批、入库、出库、预警检查等） */
    public static final int BUSINESS_TYPE_OTHER = 9;

    // ==================== Redis缓存Key前缀 ====================

    /**
     * 用户Token在Redis中的Key前缀
     * 完整Key格式：login_token:userId
     */
    public static final String REDIS_TOKEN_PREFIX = "login_token:";

    /**
     * 字典缓存的Key前缀
     * 完整Key格式：sys_dict:dictType
     */
    public static final String REDIS_DICT_PREFIX = "sys_dict:";

    /**
     * 系统配置缓存的Key前缀
     * 完整Key格式：sys_config:configKey
     */
    public static final String REDIS_CONFIG_PREFIX = "sys_config:";
}
