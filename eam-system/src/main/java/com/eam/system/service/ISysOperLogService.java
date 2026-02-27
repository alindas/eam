package com.eam.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.eam.common.core.PageResult;
import com.eam.system.domain.SysOperLog;

/**
 * 操作日志 Service接口
 * 操作日志只提供查询功能（日志不允许修改和删除）
 */
public interface ISysOperLogService extends IService<SysOperLog> {

    /**
     * 分页查询操作日志
     *
     * @param pageNum  页码
     * @param pageSize 每页大小
     * @param title    操作模块（可选）
     * @param operName 操作人员（可选）
     * @return 分页结果
     */
    PageResult<SysOperLog> selectOperLogPage(int pageNum, int pageSize, String title, String operName);

    /**
     * 新增操作日志（由AOP切面调用，不对外暴露接口）
     */
    void insertOperLog(SysOperLog operLog);
}
