package com.eam.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.eam.common.core.PageResult;
import com.eam.common.exception.BusinessException;
import com.eam.system.domain.AssetInfo;
import com.eam.system.domain.AssetScrap;
import com.eam.system.dto.AssetScrapDTO;
import com.eam.system.mapper.AssetInfoMapper;
import com.eam.system.mapper.AssetScrapMapper;
import com.eam.system.service.IAssetScrapService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * 资产报废 Service实现类
 *
 * 【报废流程】
 * 1. 申请报废（applyScrap）：填写报废原因和类型，提交申请
 * 2. 审批（approveScrap）：管理员审核报废申请
 * 3. 执行报废（executeScrap）：审批通过后，将资产状态变更为"已报废"
 *
 * 报废是资产全生命周期的最后阶段，意味着资产不再被使用。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AssetScrapServiceImpl extends ServiceImpl<AssetScrapMapper, AssetScrap>
        implements IAssetScrapService {

    private final AssetScrapMapper scrapMapper;
    private final AssetInfoMapper assetInfoMapper;

    @Override
    public PageResult<AssetScrap> selectScrapPage(int pageNum, int pageSize, String status) {
        Page<AssetScrap> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<AssetScrap> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(StringUtils.hasText(status), AssetScrap::getStatus, status);
        queryWrapper.orderByDesc(AssetScrap::getCreateTime);
        Page<AssetScrap> resultPage = scrapMapper.selectPage(page, queryWrapper);
        return PageResult.of(resultPage.getTotal(), resultPage.getRecords());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void applyScrap(AssetScrapDTO dto) {
        // 1. 验证资产
        AssetInfo asset = assetInfoMapper.selectById(dto.getAssetId());
        if (asset == null) {
            throw new BusinessException("资产不存在");
        }
        if ("4".equals(asset.getAssetStatus())) {
            throw new BusinessException("该资产已报废，不能重复申请");
        }

        // 2. 创建报废记录
        AssetScrap scrap = new AssetScrap();
        String scrapCode = "BF-" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"))
                + "-" + asset.getAssetId();
        scrap.setScrapCode(scrapCode);
        scrap.setAssetId(asset.getAssetId());
        scrap.setAssetCode(asset.getAssetCode());
        scrap.setAssetName(asset.getAssetName());
        scrap.setScrapReason(dto.getScrapReason());
        scrap.setScrapType(dto.getScrapType());
        scrap.setOriginalValue(asset.getOriginalValue());
        scrap.setCurrentValue(asset.getCurrentValue());
        scrap.setScrapValue(dto.getScrapValue());
        scrap.setScrapDate(dto.getScrapDate() != null ? dto.getScrapDate() : LocalDate.now());
        scrap.setStatus("0"); // 待审批
        scrap.setApplyTime(LocalDateTime.now());

        scrapMapper.insert(scrap);
        log.info("报废申请提交成功，单号：{}", scrapCode);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void approveScrap(AssetScrapDTO dto) {
        AssetScrap scrap = scrapMapper.selectById(dto.getScrapId());
        if (scrap == null) {
            throw new BusinessException("报废记录不存在");
        }
        if (!"0".equals(scrap.getStatus())) {
            throw new BusinessException("该报废申请已处理");
        }

        scrap.setStatus(dto.getStatus()); // 1=通过 2=驳回
        scrap.setApproveTime(LocalDateTime.now());
        scrap.setApproveRemark(dto.getApproveRemark());
        scrapMapper.updateById(scrap);

        log.info("报废审批完成，单号：{}", scrap.getScrapCode());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void executeScrap(Long scrapId) {
        AssetScrap scrap = scrapMapper.selectById(scrapId);
        if (scrap == null) {
            throw new BusinessException("报废记录不存在");
        }
        if (!"1".equals(scrap.getStatus())) {
            throw new BusinessException("只有审批通过的报废才能执行");
        }

        // 1. 更新资产状态为已报废
        AssetInfo asset = assetInfoMapper.selectById(scrap.getAssetId());
        if (asset != null) {
            asset.setAssetStatus("4"); // 已报废
            assetInfoMapper.updateById(asset);
        }

        // 2. 更新报废记录状态
        scrap.setStatus("3"); // 已执行
        scrapMapper.updateById(scrap);

        log.info("资产报废执行完成，资产编码：{}", scrap.getAssetCode());
    }
}
