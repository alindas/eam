package com.eam.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.eam.common.core.PageResult;
import com.eam.common.exception.BusinessException;
import com.eam.system.domain.AssetInfo;
import com.eam.system.domain.AssetTransfer;
import com.eam.system.domain.SysDept;
import com.eam.system.dto.AssetTransferDTO;
import com.eam.system.mapper.AssetInfoMapper;
import com.eam.system.mapper.AssetTransferMapper;
import com.eam.system.mapper.SysDeptMapper;
import com.eam.system.service.IAssetTransferService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * 资产调拨 Service实现类
 *
 * 【调拨流程说明】
 * 1. 申请阶段（applyTransfer）：
 *    用户选择要调拨的资产，填写目标部门和原因，提交申请。
 *    系统自动生成调拨单号，状态设为"待审批"。
 *
 * 2. 审批阶段（approveTransfer）：
 *    管理员审核调拨申请，可以通过或驳回。
 *    通过时状态变为"已通过"，驳回时状态变为"已驳回"。
 *
 * 3. 执行阶段（executeTransfer）：
 *    审批通过后，执行实际调拨：
 *    - 更新资产的所属部门、位置、保管人
 *    - 调拨记录状态变为"已执行"
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AssetTransferServiceImpl extends ServiceImpl<AssetTransferMapper, AssetTransfer>
        implements IAssetTransferService {

    private final AssetTransferMapper transferMapper;
    private final AssetInfoMapper assetInfoMapper;
    private final SysDeptMapper deptMapper;

    @Override
    public PageResult<AssetTransfer> selectTransferPage(int pageNum, int pageSize, String status) {
        Page<AssetTransfer> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<AssetTransfer> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(StringUtils.hasText(status), AssetTransfer::getStatus, status);
        queryWrapper.orderByDesc(AssetTransfer::getCreateTime);
        Page<AssetTransfer> resultPage = transferMapper.selectPage(page, queryWrapper);
        return PageResult.of(resultPage.getTotal(), resultPage.getRecords());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void applyTransfer(AssetTransferDTO dto) {
        // 1. 查询资产信息
        AssetInfo asset = assetInfoMapper.selectById(dto.getAssetId());
        if (asset == null) {
            throw new BusinessException("资产不存在");
        }
        if ("4".equals(asset.getAssetStatus())) {
            throw new BusinessException("已报废的资产不能调拨");
        }

        // 2. 查询调入部门信息
        SysDept toDept = deptMapper.selectById(dto.getToDeptId());
        if (toDept == null) {
            throw new BusinessException("调入部门不存在");
        }

        // 3. 创建调拨记录
        AssetTransfer transfer = new AssetTransfer();
        // 生成调拨单号：DB-yyyyMMddHHmmss-资产ID
        String transferCode = "DB-" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"))
                + "-" + asset.getAssetId();
        transfer.setTransferCode(transferCode);
        transfer.setAssetId(asset.getAssetId());
        transfer.setAssetCode(asset.getAssetCode());
        transfer.setAssetName(asset.getAssetName());

        // 调出信息（当前资产的部门和位置）
        transfer.setFromDeptId(asset.getDeptId());
        if (asset.getDeptId() != null) {
            SysDept fromDept = deptMapper.selectById(asset.getDeptId());
            if (fromDept != null) {
                transfer.setFromDeptName(fromDept.getDeptName());
            }
        }
        transfer.setFromLocation(asset.getLocationDesc());
        transfer.setFromCustodianId(asset.getCustodianId());

        // 调入信息
        transfer.setToDeptId(dto.getToDeptId());
        transfer.setToDeptName(toDept.getDeptName());
        transfer.setToLocation(dto.getToLocation());
        transfer.setToCustodianId(dto.getToCustodianId());

        // 申请信息
        transfer.setTransferReason(dto.getTransferReason());
        transfer.setStatus("0"); // 待审批
        transfer.setApplyTime(LocalDateTime.now());

        transferMapper.insert(transfer);
        log.info("调拨申请提交成功，单号：{}", transferCode);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void approveTransfer(AssetTransferDTO dto) {
        // 1. 查询调拨记录
        AssetTransfer transfer = transferMapper.selectById(dto.getTransferId());
        if (transfer == null) {
            throw new BusinessException("调拨记录不存在");
        }
        if (!"0".equals(transfer.getStatus())) {
            throw new BusinessException("该调拨申请已处理，不能重复审批");
        }

        // 2. 更新审批信息
        transfer.setStatus(dto.getStatus()); // 1=通过 2=驳回
        transfer.setApproveTime(LocalDateTime.now());
        transfer.setApproveRemark(dto.getApproveRemark());
        transferMapper.updateById(transfer);

        log.info("调拨审批完成，单号：{}，结果：{}", transfer.getTransferCode(),
                "1".equals(dto.getStatus()) ? "通过" : "驳回");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void executeTransfer(Long transferId) {
        // 1. 查询调拨记录
        AssetTransfer transfer = transferMapper.selectById(transferId);
        if (transfer == null) {
            throw new BusinessException("调拨记录不存在");
        }
        if (!"1".equals(transfer.getStatus())) {
            throw new BusinessException("只有审批通过的调拨才能执行");
        }

        // 2. 更新资产的部门、位置、保管人
        AssetInfo asset = assetInfoMapper.selectById(transfer.getAssetId());
        if (asset == null) {
            throw new BusinessException("资产不存在");
        }
        asset.setDeptId(transfer.getToDeptId());
        asset.setLocationDesc(transfer.getToLocation());
        asset.setCustodianId(transfer.getToCustodianId());
        assetInfoMapper.updateById(asset);

        // 3. 更新调拨记录状态为"已执行"
        transfer.setStatus("3");
        transfer.setExecuteTime(LocalDateTime.now());
        transferMapper.updateById(transfer);

        log.info("调拨执行完成，资产{}已从部门{}调至部门{}",
                asset.getAssetCode(), transfer.getFromDeptName(), transfer.getToDeptName());
    }
}
