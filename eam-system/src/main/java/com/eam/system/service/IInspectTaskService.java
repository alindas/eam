package com.eam.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.eam.common.core.PageResult;
import com.eam.system.domain.InspectTask;
import com.eam.system.dto.InspectRecordDTO;
import com.eam.system.dto.InspectTaskDTO;

/**
 * 点检任务 Service接口
 */
public interface IInspectTaskService extends IService<InspectTask> {

    /** 分页查询任务列表 */
    PageResult<InspectTask> selectTaskPage(InspectTaskDTO dto);

    /** 根据ID查询任务详情 */
    InspectTask selectTaskById(Long taskId);

    /** 创建临时任务 */
    void addTask(InspectTaskDTO dto);

    /** 开始执行任务 */
    void startTask(Long taskId);

    /** 提交点检结果（完成任务） */
    void submitResult(InspectRecordDTO dto);

    /** 取消任务 */
    void cancelTask(Long taskId);

    /** 审核点检记录 */
    void reviewRecord(InspectRecordDTO dto);
}
