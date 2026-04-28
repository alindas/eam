package com.eam.system.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 操作日志实体类 - 对应 sys_oper_log 表
 *
 * 记录用户在系统中的操作行为（谁在什么时间做了什么）。
 * 操作日志是系统审计的重要组成部分，用于：
 * 1. 安全审计：追踪异常操作
 * 2. 问题排查：快速定位问题
 * 3. 合规要求：满足监管要求
 */
@Data
@TableName("sys_oper_log")
public class SysOperLog {

    @TableId(value = "oper_id", type = IdType.AUTO)
    private Long operId;

    /** 操作模块 */
    private String title;

    /** 业务类型（0查询 1新增 2修改 3删除 4导出） */
    private Integer businessType;

    /** 调用方法（类名.方法名） */
    private String method;

    /** HTTP请求方式 */
    private String requestMethod;

    /** 操作人员 */
    private String operName;

    /** 操作人所属部门 */
    private String deptName;

    /** 请求URL */
    private String operUrl;

    /** 操作IP */
    private String operIp;

    /** 请求参数 */
    private String operParam;

    /** 返回结果 */
    private String jsonResult;

    /** 操作状态（0成功 1失败） */
    private Integer status;

    /** 错误信息 */
    private String errorMsg;

    /** 操作时间 */
    private LocalDateTime operTime;

    /** 耗时（毫秒） */
    private Long costTime;
}
