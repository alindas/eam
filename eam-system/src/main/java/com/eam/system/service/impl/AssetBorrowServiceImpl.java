package com.eam.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.eam.common.core.PageResult;
import com.eam.common.exception.BusinessException;
import com.eam.system.domain.AssetBorrow;
import com.eam.system.domain.AssetInfo;
import com.eam.system.domain.SysEmployee;
import com.eam.system.dto.AssetBorrowDTO;
import com.eam.system.mapper.AssetBorrowMapper;
import com.eam.system.mapper.AssetInfoMapper;
import com.eam.system.mapper.SysEmployeeMapper;
import com.eam.system.service.IAssetBorrowService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * 资产借用 Service实现类
 *
 * 【借用流程】
 * 1. 申请借用（applyBorrow）：员工选择资产，填写借用原因和预计归还日期
 * 2. 审批（approveBorrow）：管理员审核，通过后状态变为"已借出"
 * 3. 归还（returnAsset）：借用人归还设备，填写归还状况，状态变为"已归还"
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AssetBorrowServiceImpl extends ServiceImpl<AssetBorrowMapper, AssetBorrow>
        implements IAssetBorrowService {

    private final AssetBorrowMapper borrowMapper;
    private final AssetInfoMapper assetInfoMapper;
    private final SysEmployeeMapper employeeMapper;

    @Override
    public PageResult<AssetBorrow> selectBorrowPage(int pageNum, int pageSize, String status) {
        Page<AssetBorrow> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<AssetBorrow> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(StringUtils.hasText(status), AssetBorrow::getStatus, status);
        queryWrapper.orderByDesc(AssetBorrow::getCreateTime);
        Page<AssetBorrow> resultPage = borrowMapper.selectPage(page, queryWrapper);
        return PageResult.of(resultPage.getTotal(), resultPage.getRecords());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void applyBorrow(AssetBorrowDTO dto) {
        // 1. 验证资产
        AssetInfo asset = assetInfoMapper.selectById(dto.getAssetId());
        if (asset == null) {
            throw new BusinessException("资产不存在");
        }
        if (!"1".equals(asset.getAssetStatus())) {
            throw new BusinessException("只有在用状态的资产才能借用");
        }

        // 2. 验证借用人
        SysEmployee borrower = employeeMapper.selectById(dto.getBorrowerId());
        if (borrower == null) {
            throw new BusinessException("借用人不存在");
        }

        // 3. 创建借用记录
        AssetBorrow borrow = new AssetBorrow();
        String borrowCode = "JY-" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"))
                + "-" + asset.getAssetId();
        borrow.setBorrowCode(borrowCode);
        borrow.setAssetId(asset.getAssetId());
        borrow.setAssetCode(asset.getAssetCode());
        borrow.setAssetName(asset.getAssetName());
        borrow.setBorrowerId(dto.getBorrowerId());
        borrow.setBorrowerName(borrower.getEmpName());
        borrow.setBorrowerDeptId(borrower.getDeptId());
        borrow.setBorrowReason(dto.getBorrowReason());
        borrow.setExpectedReturnDate(dto.getExpectedReturnDate());
        borrow.setStatus("0"); // 待审批

        borrowMapper.insert(borrow);
        log.info("借用申请提交成功，单号：{}", borrowCode);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void approveBorrow(AssetBorrowDTO dto) {
        AssetBorrow borrow = borrowMapper.selectById(dto.getBorrowId());
        if (borrow == null) {
            throw new BusinessException("借用记录不存在");
        }
        if (!"0".equals(borrow.getStatus())) {
            throw new BusinessException("该借用申请已处理");
        }

        borrow.setStatus(dto.getStatus()); // 1=已借出（通过） 3=已驳回
        borrow.setApproveTime(LocalDateTime.now());
        borrow.setApproveRemark(dto.getApproveRemark());

        // 如果审批通过，设置借出日期
        if ("1".equals(dto.getStatus())) {
            borrow.setBorrowDate(LocalDate.now());
        }

        borrowMapper.updateById(borrow);
        log.info("借用审批完成，单号：{}", borrow.getBorrowCode());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void returnAsset(AssetBorrowDTO dto) {
        AssetBorrow borrow = borrowMapper.selectById(dto.getBorrowId());
        if (borrow == null) {
            throw new BusinessException("借用记录不存在");
        }
        if (!"1".equals(borrow.getStatus()) && !"4".equals(borrow.getStatus())) {
            throw new BusinessException("只有已借出或超期的记录才能归还");
        }

        // 更新归还信息
        borrow.setActualReturnDate(LocalDate.now());
        borrow.setReturnCondition(dto.getReturnCondition());
        borrow.setStatus("2"); // 已归还

        borrowMapper.updateById(borrow);
        log.info("资产归还成功，单号：{}", borrow.getBorrowCode());
    }
}
