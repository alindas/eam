package com.eam.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.eam.common.core.PageResult;
import com.eam.common.exception.BusinessException;
import com.eam.system.domain.AssetInfo;
import com.eam.system.domain.AssetRepair;
import com.eam.system.domain.SysEmployee;
import com.eam.system.dto.AssetRepairDTO;
import com.eam.system.mapper.AssetInfoMapper;
import com.eam.system.mapper.AssetRepairMapper;
import com.eam.system.mapper.SysEmployeeMapper;
import com.eam.system.service.IAssetRepairService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * 资产维修记录 Service实现类
 *
 * 【维修流程】
 * 1. 报修（addRepair）：发现故障，提交维修申请 → 状态：待维修
 * 2. 开始维修（updateRepair）：指派维修人员 → 状态：维修中
 *    同时将资产状态变更为"维修中"
 * 3. 完成维修（completeRepair）：填写维修内容和费用 → 状态：已完成
 * 4. 验收（acceptRepair）：验收人确认维修质量 → 状态：已验收
 *    同时将资产状态恢复为"在用"
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AssetRepairServiceImpl extends ServiceImpl<AssetRepairMapper, AssetRepair>
        implements IAssetRepairService {

    private final AssetRepairMapper repairMapper;
    private final AssetInfoMapper assetInfoMapper;
    private final SysEmployeeMapper employeeMapper;

    @Override
    public PageResult<AssetRepair> selectRepairPage(int pageNum, int pageSize, String status, Long assetId) {
        Page<AssetRepair> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<AssetRepair> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(StringUtils.hasText(status), AssetRepair::getStatus, status);
        queryWrapper.eq(assetId != null, AssetRepair::getAssetId, assetId);
        queryWrapper.orderByDesc(AssetRepair::getCreateTime);
        Page<AssetRepair> resultPage = repairMapper.selectPage(page, queryWrapper);
        return PageResult.of(resultPage.getTotal(), resultPage.getRecords());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addRepair(AssetRepairDTO dto) {
        // 验证资产
        AssetInfo asset = assetInfoMapper.selectById(dto.getAssetId());
        if (asset == null) {
            throw new BusinessException("资产不存在");
        }

        // 创建维修记录
        AssetRepair repair = new AssetRepair();
        String repairCode = "WX-" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"))
                + "-" + asset.getAssetId();
        repair.setRepairCode(repairCode);
        repair.setAssetId(asset.getAssetId());
        repair.setAssetCode(asset.getAssetCode());
        repair.setAssetName(asset.getAssetName());
        repair.setFaultDescription(dto.getFaultDescription());
        repair.setFaultTime(LocalDateTime.now());
        repair.setFaultLevel(dto.getFaultLevel());
        repair.setStatus("0"); // 待维修

        repairMapper.insert(repair);

        // 将资产状态变更为"维修中"
        asset.setAssetStatus("3");
        assetInfoMapper.updateById(asset);

        log.info("维修记录创建成功，单号：{}", repairCode);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateRepair(AssetRepairDTO dto) {
        AssetRepair repair = repairMapper.selectById(dto.getRepairId());
        if (repair == null) {
            throw new BusinessException("维修记录不存在");
        }

        // 指派维修人员
        if (dto.getRepairUserId() != null) {
            repair.setRepairUserId(dto.getRepairUserId());
            SysEmployee repairUser = employeeMapper.selectById(dto.getRepairUserId());
            if (repairUser != null) {
                repair.setRepairUserName(repairUser.getEmpName());
            }
        }

        // 更新维修状态为维修中
        if ("0".equals(repair.getStatus())) {
            repair.setStatus("1"); // 维修中
            repair.setRepairStartTime(LocalDateTime.now());
        }

        repair.setRepairContent(dto.getRepairContent());
        repair.setRepairCost(dto.getRepairCost());
        repair.setSparePartsUsed(dto.getSparePartsUsed());

        repairMapper.updateById(repair);
        log.info("维修记录更新，单号：{}", repair.getRepairCode());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void completeRepair(Long repairId, AssetRepairDTO dto) {
        AssetRepair repair = repairMapper.selectById(repairId);
        if (repair == null) {
            throw new BusinessException("维修记录不存在");
        }
        if (!"1".equals(repair.getStatus())) {
            throw new BusinessException("只有维修中的记录才能标记为完成");
        }

        repair.setStatus("2"); // 已完成
        repair.setRepairEndTime(LocalDateTime.now());
        if (dto != null) {
            if (dto.getRepairContent() != null) repair.setRepairContent(dto.getRepairContent());
            if (dto.getRepairCost() != null) repair.setRepairCost(dto.getRepairCost());
            if (dto.getSparePartsUsed() != null) repair.setSparePartsUsed(dto.getSparePartsUsed());
        }

        repairMapper.updateById(repair);
        log.info("维修完成，单号：{}", repair.getRepairCode());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void acceptRepair(Long repairId, AssetRepairDTO dto) {
        AssetRepair repair = repairMapper.selectById(repairId);
        if (repair == null) {
            throw new BusinessException("维修记录不存在");
        }
        if (!"2".equals(repair.getStatus())) {
            throw new BusinessException("只有已完成的维修才能验收");
        }

        // 验收
        repair.setStatus("3"); // 已验收
        repair.setAcceptTime(LocalDateTime.now());
        if (dto != null) {
            repair.setAcceptRemark(dto.getAcceptRemark());
        }
        repairMapper.updateById(repair);

        // 将资产状态恢复为"在用"
        AssetInfo asset = assetInfoMapper.selectById(repair.getAssetId());
        if (asset != null && "3".equals(asset.getAssetStatus())) {
            asset.setAssetStatus("1"); // 在用
            assetInfoMapper.updateById(asset);
        }

        log.info("维修验收完成，单号：{}，资产已恢复在用状态", repair.getRepairCode());
    }
}
