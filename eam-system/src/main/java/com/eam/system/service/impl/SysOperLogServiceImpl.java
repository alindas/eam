package com.eam.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.eam.common.core.PageResult;
import com.eam.system.domain.SysOperLog;
import com.eam.system.mapper.SysOperLogMapper;
import com.eam.system.service.ISysOperLogService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 操作日志 Service实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SysOperLogServiceImpl extends ServiceImpl<SysOperLogMapper, SysOperLog> implements ISysOperLogService {

    private final SysOperLogMapper operLogMapper;

    @Override
    public PageResult<SysOperLog> selectOperLogPage(int pageNum, int pageSize, String title, String operName) {
        Page<SysOperLog> page = new Page<>(pageNum, pageSize);

        LambdaQueryWrapper<SysOperLog> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.like(StringUtils.hasText(title), SysOperLog::getTitle, title);
        queryWrapper.like(StringUtils.hasText(operName), SysOperLog::getOperName, operName);
        queryWrapper.orderByDesc(SysOperLog::getOperTime);

        Page<SysOperLog> resultPage = operLogMapper.selectPage(page, queryWrapper);
        return PageResult.of(resultPage.getTotal(), resultPage.getRecords());
    }

    @Override
    public void insertOperLog(SysOperLog operLog) {
        operLogMapper.insert(operLog);
    }
}
