package com.eam.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.eam.common.core.PageResult;
import com.eam.common.exception.BusinessException;
import com.eam.system.domain.*;
import com.eam.system.dto.InspectRecordDTO;
import com.eam.system.dto.InspectTaskDTO;
import com.eam.system.mapper.*;
import com.eam.system.service.IInspectTaskService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * 点检任务 Service实现类
 *
 * 【核心业务流程】
 * 1. 创建任务 → 状态"待执行"
 * 2. 开始执行 → 状态"执行中"，记录实际开始时间
 * 3. 提交结果 → 状态"已完成"，生成点检记录和明细
 *    系统自动判断每个检查项是否异常
 * 4. 审核 → 管理员审核点检结果
 *
 * 【异常自动判断逻辑】
 * 对于数值型检查项：
 * - 如果实际值在 [下限, 上限] 范围内 → 正常
 * - 如果超出范围 → 异常
 * 对于选择型/文本型：由提交人标注
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class InspectTaskServiceImpl extends ServiceImpl<InspectTaskMapper, InspectTask>
        implements IInspectTaskService {

    private final InspectTaskMapper taskMapper;
    private final InspectRecordMapper recordMapper;
    private final InspectRecordItemMapper recordItemMapper;
    private final InspectItemMapper itemMapper;
    private final AssetInfoMapper assetInfoMapper;
    private final SysEmployeeMapper employeeMapper;

    @Override
    public PageResult<InspectTask> selectTaskPage(InspectTaskDTO dto) {
        Page<InspectTask> page = new Page<>(dto.getPageNum(), dto.getPageSize());
        LambdaQueryWrapper<InspectTask> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.like(StringUtils.hasText(dto.getTaskName()),
                InspectTask::getTaskName, dto.getTaskName());
        queryWrapper.eq(StringUtils.hasText(dto.getStatus()),
                InspectTask::getStatus, dto.getStatus());
        queryWrapper.eq(dto.getAssetId() != null,
                InspectTask::getAssetId, dto.getAssetId());
        queryWrapper.eq(dto.getAssignUserId() != null,
                InspectTask::getAssignUserId, dto.getAssignUserId());
        queryWrapper.orderByDesc(InspectTask::getCreateTime);

        Page<InspectTask> resultPage = taskMapper.selectPage(page, queryWrapper);
        return PageResult.of(resultPage.getTotal(), resultPage.getRecords());
    }

    @Override
    public InspectTask selectTaskById(Long taskId) {
        InspectTask task = taskMapper.selectById(taskId);
        if (task == null) {
            throw new BusinessException("点检任务不存在");
        }
        return task;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addTask(InspectTaskDTO dto) {
        // 验证资产
        AssetInfo asset = assetInfoMapper.selectById(dto.getAssetId());
        if (asset == null) {
            throw new BusinessException("资产不存在");
        }

        InspectTask task = new InspectTask();
        String taskCode = "DJ-" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"))
                + "-" + dto.getAssetId();
        task.setTaskCode(taskCode);
        task.setTaskName(dto.getTaskName());
        task.setStandardId(dto.getStandardId());
        task.setAssetId(dto.getAssetId());
        task.setAssetCode(asset.getAssetCode());
        task.setAssetName(asset.getAssetName());

        if (dto.getAssignUserId() != null) {
            task.setAssignUserId(dto.getAssignUserId());
            SysEmployee emp = employeeMapper.selectById(dto.getAssignUserId());
            if (emp != null) {
                task.setAssignUserName(emp.getEmpName());
            }
        }

        task.setPlanStartTime(dto.getPlanStartTime());
        task.setPlanEndTime(dto.getPlanEndTime());
        task.setStatus("0"); // 待执行
        task.setTaskType("1"); // 临时任务

        taskMapper.insert(task);
        log.info("创建临时点检任务：{}", taskCode);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void startTask(Long taskId) {
        InspectTask task = taskMapper.selectById(taskId);
        if (task == null) {
            throw new BusinessException("任务不存在");
        }
        if (!"0".equals(task.getStatus())) {
            throw new BusinessException("只有待执行的任务才能开始");
        }

        task.setStatus("1"); // 执行中
        task.setActualStartTime(LocalDateTime.now());
        taskMapper.updateById(task);
        log.info("点检任务开始执行：{}", task.getTaskCode());
    }

    /**
     * 提交点检结果
     *
     * 【处理流程】
     * 1. 更新任务状态为"已完成"
     * 2. 创建点检记录（InspectRecord）
     * 3. 保存每个检查项的结果（InspectRecordItem）
     * 4. 自动判断数值型检查项是否异常
     * 5. 统计异常项数量，确定综合结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void submitResult(InspectRecordDTO dto) {
        InspectTask task = taskMapper.selectById(dto.getTaskId());
        if (task == null) {
            throw new BusinessException("任务不存在");
        }
        if ("2".equals(task.getStatus()) || "4".equals(task.getStatus())) {
            throw new BusinessException("该任务已完成或已取消");
        }

        // 1. 更新任务状态
        task.setStatus("2"); // 已完成
        task.setActualEndTime(LocalDateTime.now());

        // 2. 创建点检记录
        InspectRecord record = new InspectRecord();
        record.setTaskId(task.getTaskId());
        record.setAssetId(task.getAssetId());
        record.setAssetCode(task.getAssetCode());
        record.setInspectorId(task.getAssignUserId());
        record.setInspectorName(task.getAssignUserName());
        record.setInspectTime(LocalDateTime.now());
        record.setPhotoUrls(dto.getPhotoUrls());
        record.setSummary(dto.getSummary());
        record.setStatus("0"); // 待审核

        // 3. 保存检查项结果并统计异常
        int abnormalCount = 0;
        int totalCount = 0;
        String worstResult = "0"; // 0正常

        if (dto.getItems() != null && !dto.getItems().isEmpty()) {
            totalCount = dto.getItems().size();
            for (InspectRecordItem item : dto.getItems()) {
                // 对数值型项目自动判断是否异常
                if (item.getItemId() != null) {
                    InspectItem standardItem = itemMapper.selectById(item.getItemId());
                    if (standardItem != null && "1".equals(standardItem.getItemType())) {
                        // 数值型：自动判断
                        boolean isAbnormal = checkNumericAbnormal(
                                item.getActualValue(),
                                standardItem.getUpperLimit(),
                                standardItem.getLowerLimit()
                        );
                        item.setIsNormal(isAbnormal ? "1" : "0");
                    }
                    // 冗余字段
                    if (standardItem != null) {
                        item.setItemName(standardItem.getItemName());
                        item.setStandardValue(standardItem.getStandardValue());
                    }
                }

                if ("1".equals(item.getIsNormal())) {
                    abnormalCount++;
                    // 更新最严重的异常等级
                    if ("2".equals(item.getAbnormalLevel())) {
                        worstResult = "2"; // 严重异常
                    } else if ("0".equals(worstResult)) {
                        worstResult = "1"; // 一般异常
                    }
                }
            }
        }

        record.setAbnormalCount(abnormalCount);
        record.setTotalCount(totalCount);
        record.setResult(worstResult);
        recordMapper.insert(record);

        // 保存明细记录
        if (dto.getItems() != null) {
            for (InspectRecordItem item : dto.getItems()) {
                item.setRecordId(record.getRecordId());
                item.setCreateTime(LocalDateTime.now());
                recordItemMapper.insert(item);
            }
        }

        // 更新任务的综合结果
        task.setResult(abnormalCount > 0 ? "1" : "0");
        taskMapper.updateById(task);

        log.info("点检结果提交成功，任务：{}，异常项：{}/{}", task.getTaskCode(), abnormalCount, totalCount);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelTask(Long taskId) {
        InspectTask task = taskMapper.selectById(taskId);
        if (task == null) {
            throw new BusinessException("任务不存在");
        }
        if ("2".equals(task.getStatus())) {
            throw new BusinessException("已完成的任务不能取消");
        }
        task.setStatus("4"); // 已取消
        taskMapper.updateById(task);
        log.info("点检任务已取消：{}", task.getTaskCode());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void reviewRecord(InspectRecordDTO dto) {
        InspectRecord record = recordMapper.selectById(dto.getRecordId());
        if (record == null) {
            throw new BusinessException("点检记录不存在");
        }
        if (!"0".equals(record.getStatus())) {
            throw new BusinessException("该记录已审核");
        }

        record.setStatus(dto.getReviewStatus()); // 1=审核通过 2=驳回
        record.setReviewTime(LocalDateTime.now());
        record.setReviewRemark(dto.getReviewRemark());
        recordMapper.updateById(record);

        log.info("点检记录审核完成，记录ID：{}", dto.getRecordId());
    }

    /**
     * 检查数值型检查项是否异常
     *
     * @param actualValue 实际测量值
     * @param upperLimit  上限值
     * @param lowerLimit  下限值
     * @return true=异常 false=正常
     */
    private boolean checkNumericAbnormal(String actualValue, String upperLimit, String lowerLimit) {
        try {
            double actual = Double.parseDouble(actualValue);
            if (upperLimit != null && !upperLimit.isEmpty()) {
                if (actual > Double.parseDouble(upperLimit)) return true;
            }
            if (lowerLimit != null && !lowerLimit.isEmpty()) {
                if (actual < Double.parseDouble(lowerLimit)) return true;
            }
            return false;
        } catch (NumberFormatException e) {
            // 无法解析为数字，由人工判断
            return false;
        }
    }
}
