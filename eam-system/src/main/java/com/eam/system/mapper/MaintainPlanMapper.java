package com.eam.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.eam.system.domain.MaintainPlan;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 维保计划 Mapper 接口
 *
 * 【自定义方法说明】
 * selectDuePlans：查询已到期需要执行的维保计划
 * 用于定时任务扫描，自动生成维修工单或发送维保提醒。
 */
@Mapper
public interface MaintainPlanMapper extends BaseMapper<MaintainPlan> {

    /**
     * 查询已到期的维保计划（下次维保时间 <= 当前时间 且 状态为启用）
     * 用于定时任务检查和预警通知生成
     *
     * @return 到期的维保计划列表
     */
    List<MaintainPlan> selectDuePlans();
}
