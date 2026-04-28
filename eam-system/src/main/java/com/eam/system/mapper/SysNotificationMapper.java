package com.eam.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.eam.system.domain.SysNotification;
import org.apache.ibatis.annotations.Mapper;

/**
 * 系统通知 Mapper 接口
 *
 * 通知的查询条件（按接收者、已读状态、类型）都比较简单，
 * 使用 MyBatis Plus 的 LambdaQueryWrapper 即可，无需自定义 XML。
 * 数据库已建立 idx_receiver_read 联合索引优化查询性能。
 */
@Mapper
public interface SysNotificationMapper extends BaseMapper<SysNotification> {
}
