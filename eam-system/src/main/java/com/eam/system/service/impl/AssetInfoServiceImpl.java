package com.eam.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.eam.common.core.PageResult;
import com.eam.common.exception.BusinessException;
import com.eam.system.domain.AssetDepreciation;
import com.eam.system.domain.AssetInfo;
import com.eam.system.domain.SysDept;
import com.eam.system.domain.SysEmployee;
import com.eam.system.dto.AssetDTO;
import com.eam.system.mapper.AssetDepreciationMapper;
import com.eam.system.mapper.AssetInfoMapper;
import com.eam.system.mapper.SysDeptMapper;
import com.eam.system.mapper.SysEmployeeMapper;
import com.eam.system.service.IAssetInfoService;
import com.eam.system.vo.AssetVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

/**
 * 资产信息 Service实现类
 *
 * 【核心业务逻辑】
 * 1. 资产CRUD：新增、修改、删除、查询
 * 2. 资产折旧计算：支持直线法和双倍余额递减法
 * 3. 资产状态管理：在用、闲置、维修中、已报废
 * 4. 字段翻译：将字典编码翻译为可读文本
 *
 * 【折旧计算说明】
 * 折旧是将固定资产的成本按使用年限分摊的过程。
 * 本系统支持两种折旧方法：
 *
 * 1. 直线法（Straight-Line Method）：
 *    月折旧额 = (原值 - 残值) ÷ (使用年限 × 12)
 *    特点：每月折旧金额相同
 *
 * 2. 双倍余额递减法（Double Declining Balance）：
 *    年折旧率 = 2 ÷ 使用年限
 *    月折旧额 = 期初净值 × 年折旧率 ÷ 12
 *    最后两年改用直线法
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AssetInfoServiceImpl extends ServiceImpl<AssetInfoMapper, AssetInfo> implements IAssetInfoService {

    private final AssetInfoMapper assetInfoMapper;
    private final AssetDepreciationMapper depreciationMapper;
    private final SysDeptMapper deptMapper;
    private final SysEmployeeMapper employeeMapper;

    @Override
    public PageResult<AssetVO> selectAssetPage(AssetDTO assetDTO) {
        // 1. 构建分页对象
        Page<AssetInfo> page = new Page<>(assetDTO.getPageNum(), assetDTO.getPageSize());

        // 2. 构建查询条件
        LambdaQueryWrapper<AssetInfo> queryWrapper = new LambdaQueryWrapper<>();

        // 模糊查询：资产编码、资产名称
        queryWrapper.like(StringUtils.hasText(assetDTO.getAssetCode()),
                AssetInfo::getAssetCode, assetDTO.getAssetCode());
        queryWrapper.like(StringUtils.hasText(assetDTO.getAssetName()),
                AssetInfo::getAssetName, assetDTO.getAssetName());

        // 精确查询：类别、状态、部门
        queryWrapper.eq(StringUtils.hasText(assetDTO.getAssetCategory()),
                AssetInfo::getAssetCategory, assetDTO.getAssetCategory());
        queryWrapper.eq(StringUtils.hasText(assetDTO.getAssetStatus()),
                AssetInfo::getAssetStatus, assetDTO.getAssetStatus());
        queryWrapper.eq(assetDTO.getDeptId() != null,
                AssetInfo::getDeptId, assetDTO.getDeptId());

        // 按创建时间倒序
        queryWrapper.orderByDesc(AssetInfo::getCreateTime);

        // 3. 执行分页查询
        Page<AssetInfo> resultPage = assetInfoMapper.selectPage(page, queryWrapper);

        // 4. 实体转VO（添加翻译字段）
        List<AssetVO> voList = new ArrayList<>();
        for (AssetInfo asset : resultPage.getRecords()) {
            AssetVO vo = convertToVO(asset);
            voList.add(vo);
        }

        return PageResult.of(resultPage.getTotal(), voList);
    }

    @Override
    public AssetVO selectAssetById(Long assetId) {
        AssetInfo asset = assetInfoMapper.selectById(assetId);
        if (asset == null) {
            throw new BusinessException("资产不存在");
        }
        return convertToVO(asset);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addAsset(AssetDTO assetDTO) {
        // 1. 检查资产编码唯一性
        AssetInfo existing = assetInfoMapper.selectByAssetCode(assetDTO.getAssetCode());
        if (existing != null) {
            throw new BusinessException("资产编码'" + assetDTO.getAssetCode() + "'已存在");
        }

        // 2. 创建资产实体
        AssetInfo asset = new AssetInfo();
        BeanUtils.copyProperties(assetDTO, asset);

        // 3. 初始化财务字段
        if (asset.getOriginalValue() != null) {
            // 新资产的当前净值等于原值
            asset.setCurrentValue(asset.getOriginalValue());
            asset.setAccumulatedDepreciation(BigDecimal.ZERO);
        }
        // 默认折旧方法：直线法
        if (!StringUtils.hasText(asset.getDepreciationMethod())) {
            asset.setDepreciationMethod("straight");
        }
        // 默认资产状态：在用
        if (!StringUtils.hasText(asset.getAssetStatus())) {
            asset.setAssetStatus("1");
        }

        // 4. 插入数据库
        assetInfoMapper.insert(asset);
        log.info("新增资产成功，资产编码：{}", asset.getAssetCode());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateAsset(AssetDTO assetDTO) {
        // 1. 检查资产是否存在
        AssetInfo existingAsset = assetInfoMapper.selectById(assetDTO.getAssetId());
        if (existingAsset == null) {
            throw new BusinessException("资产不存在");
        }

        // 2. 如果修改了资产编码，检查新编码的唯一性
        if (StringUtils.hasText(assetDTO.getAssetCode())
                && !assetDTO.getAssetCode().equals(existingAsset.getAssetCode())) {
            AssetInfo codeCheck = assetInfoMapper.selectByAssetCode(assetDTO.getAssetCode());
            if (codeCheck != null) {
                throw new BusinessException("资产编码'" + assetDTO.getAssetCode() + "'已被使用");
            }
        }

        // 3. 复制属性并更新
        AssetInfo asset = new AssetInfo();
        BeanUtils.copyProperties(assetDTO, asset);
        assetInfoMapper.updateById(asset);

        log.info("修改资产成功，资产ID：{}", assetDTO.getAssetId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteAsset(Long assetId) {
        AssetInfo asset = assetInfoMapper.selectById(assetId);
        if (asset == null) {
            throw new BusinessException("资产不存在");
        }
        // MyBatis Plus的逻辑删除会自动将 del_flag 设为 '1'
        assetInfoMapper.deleteById(assetId);
        log.info("删除资产成功，资产ID：{}", assetId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteAssetByIds(List<Long> assetIds) {
        assetInfoMapper.deleteBatchIds(assetIds);
        log.info("批量删除资产成功，数量：{}", assetIds.size());
    }

    /**
     * 计算指定年月的资产折旧
     *
     * 【折旧计算逻辑】
     * 1. 查询所有状态为"在用"且有启用日期的资产
     * 2. 对每个资产，根据折旧方法计算月折旧金额
     * 3. 生成折旧记录并更新资产净值
     *
     * 【直线法公式】
     * 月折旧额 = (原值 × (1 - 残值率)) ÷ (使用年限 × 12)
     *
     * 【双倍余额递减法公式】
     * 年折旧率 = 2 ÷ 使用年限
     * 月折旧额 = 期初净值 × 年折旧率 ÷ 12
     * 最后两年切换为直线法：月折旧额 = (期初净值 - 残值) ÷ 24
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void calculateDepreciation(int year, int month) {
        log.info("开始计算 {}-{} 月资产折旧", year, month);

        // 1. 查询所有在用且有启用日期的资产
        LambdaQueryWrapper<AssetInfo> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(AssetInfo::getAssetStatus, "1");            // 在用状态
        queryWrapper.isNotNull(AssetInfo::getStartUseDate);          // 有启用日期
        queryWrapper.isNotNull(AssetInfo::getOriginalValue);         // 有原值
        queryWrapper.gt(AssetInfo::getOriginalValue, BigDecimal.ZERO); // 原值大于0
        List<AssetInfo> assets = assetInfoMapper.selectList(queryWrapper);

        for (AssetInfo asset : assets) {
            try {
                // 检查是否已计算过该月折旧（防止重复计算）
                LambdaQueryWrapper<AssetDepreciation> depQuery = new LambdaQueryWrapper<>();
                depQuery.eq(AssetDepreciation::getAssetId, asset.getAssetId());
                depQuery.eq(AssetDepreciation::getDepreciationYear, year);
                depQuery.eq(AssetDepreciation::getDepreciationMonth, month);
                if (depreciationMapper.selectCount(depQuery) > 0) {
                    log.debug("资产{}的{}-{}月折旧已计算，跳过", asset.getAssetCode(), year, month);
                    continue;
                }

                // 检查启用日期是否在当前计算月之前
                LocalDate calcDate = LocalDate.of(year, month, 1);
                if (asset.getStartUseDate().isAfter(calcDate)) {
                    continue; // 尚未启用，不需要折旧
                }

                // 计算月折旧金额
                BigDecimal monthlyDepreciation = calculateMonthlyDepreciation(asset, year, month);

                // 如果折旧金额为0或净值已为残值，跳过
                if (monthlyDepreciation.compareTo(BigDecimal.ZERO) <= 0) {
                    continue;
                }

                // 2. 创建折旧记录
                AssetDepreciation record = new AssetDepreciation();
                record.setAssetId(asset.getAssetId());
                record.setAssetCode(asset.getAssetCode());
                record.setDepreciationYear(year);
                record.setDepreciationMonth(month);
                record.setDepreciationMethod(asset.getDepreciationMethod());
                record.setOriginalValue(asset.getOriginalValue());
                record.setBeginValue(asset.getCurrentValue());
                record.setDepreciationAmount(monthlyDepreciation);

                // 累计折旧 = 之前的累计 + 本期
                BigDecimal newAccumulated = asset.getAccumulatedDepreciation().add(monthlyDepreciation);
                record.setAccumulatedAmount(newAccumulated);

                // 期末净值 = 期初净值 - 本期折旧
                BigDecimal endValue = asset.getCurrentValue().subtract(monthlyDepreciation);
                record.setEndValue(endValue);
                record.setCreateBy("system");

                depreciationMapper.insert(record);

                // 3. 更新资产的净值和累计折旧
                asset.setCurrentValue(endValue);
                asset.setAccumulatedDepreciation(newAccumulated);
                assetInfoMapper.updateById(asset);

                log.debug("资产{}折旧计算完成，本期折旧：{}", asset.getAssetCode(), monthlyDepreciation);

            } catch (Exception e) {
                log.error("资产{}折旧计算失败：{}", asset.getAssetCode(), e.getMessage(), e);
                // 单个资产折旧失败不影响其他资产
            }
        }

        log.info("{}-{} 月资产折旧计算完成，共处理 {} 项资产", year, month, assets.size());
    }

    /**
     * 计算单个资产的月折旧金额
     *
     * @param asset 资产信息
     * @param year  年份
     * @param month 月份
     * @return 月折旧金额
     */
    private BigDecimal calculateMonthlyDepreciation(AssetInfo asset, int year, int month) {
        BigDecimal originalValue = asset.getOriginalValue();
        BigDecimal currentValue = asset.getCurrentValue();
        int usefulLife = asset.getUsefulLife();
        BigDecimal residualRate = asset.getResidualRate().divide(new BigDecimal("100"), 4, RoundingMode.HALF_UP);
        // 残值 = 原值 × 残值率
        BigDecimal residualValue = originalValue.multiply(residualRate).setScale(2, RoundingMode.HALF_UP);

        // 如果当前净值已经等于或小于残值，不再折旧
        if (currentValue.compareTo(residualValue) <= 0) {
            return BigDecimal.ZERO;
        }

        // 已使用月数
        long usedMonths = ChronoUnit.MONTHS.between(asset.getStartUseDate(),
                LocalDate.of(year, month, 1));
        int totalMonths = usefulLife * 12;

        if ("double_declining".equals(asset.getDepreciationMethod())) {
            // ===== 双倍余额递减法 =====
            BigDecimal annualRate = new BigDecimal("2").divide(
                    new BigDecimal(usefulLife), 6, RoundingMode.HALF_UP);

            // 最后两年（24个月）改用直线法
            if (usedMonths >= (long)(totalMonths - 24)) {
                BigDecimal remaining = currentValue.subtract(residualValue);
                long remainingMonths = totalMonths - usedMonths;
                if (remainingMonths <= 0) return BigDecimal.ZERO;
                return remaining.divide(new BigDecimal(remainingMonths), 2, RoundingMode.HALF_UP);
            } else {
                // 月折旧额 = 期初净值 × 年折旧率 ÷ 12
                BigDecimal monthly = currentValue.multiply(annualRate)
                        .divide(new BigDecimal("12"), 2, RoundingMode.HALF_UP);
                // 确保折旧后净值不低于残值
                if (currentValue.subtract(monthly).compareTo(residualValue) < 0) {
                    monthly = currentValue.subtract(residualValue);
                }
                return monthly;
            }
        } else {
            // ===== 直线法（默认） =====
            // 月折旧额 = (原值 - 残值) ÷ 总月数
            if (usedMonths >= totalMonths) return BigDecimal.ZERO;
            BigDecimal monthly = originalValue.subtract(residualValue)
                    .divide(new BigDecimal(totalMonths), 2, RoundingMode.HALF_UP);
            // 确保折旧后净值不低于残值
            if (currentValue.subtract(monthly).compareTo(residualValue) < 0) {
                monthly = currentValue.subtract(residualValue);
            }
            return monthly;
        }
    }

    /**
     * 实体转VO（添加翻译字段和计算字段）
     *
     * 【翻译字段】
     * 数据库中存储的是ID或编码（如dept_id=3），
     * 前端展示需要的是名称（如"设备部"），
     * 这个"翻译"过程就在这里完成。
     */
    private AssetVO convertToVO(AssetInfo asset) {
        AssetVO vo = new AssetVO();
        BeanUtils.copyProperties(asset, vo);

        // 翻译部门名称
        if (asset.getDeptId() != null) {
            SysDept dept = deptMapper.selectById(asset.getDeptId());
            if (dept != null) {
                vo.setDeptName(dept.getDeptName());
            }
        }

        // 翻译保管人姓名
        if (asset.getCustodianId() != null) {
            SysEmployee employee = employeeMapper.selectById(asset.getCustodianId());
            if (employee != null) {
                vo.setCustodianName(employee.getEmpName());
            }
        }

        // 翻译折旧方法名称
        if ("straight".equals(asset.getDepreciationMethod())) {
            vo.setDepreciationMethodName("直线法");
        } else if ("double_declining".equals(asset.getDepreciationMethod())) {
            vo.setDepreciationMethodName("双倍余额递减法");
        }

        // 计算资产成新率：当前净值 ÷ 原值 × 100
        if (asset.getOriginalValue() != null && asset.getOriginalValue().compareTo(BigDecimal.ZERO) > 0
                && asset.getCurrentValue() != null) {
            BigDecimal newRate = asset.getCurrentValue()
                    .divide(asset.getOriginalValue(), 4, RoundingMode.HALF_UP)
                    .multiply(new BigDecimal("100"))
                    .setScale(2, RoundingMode.HALF_UP);
            vo.setNewRate(newRate);
        }

        // 计算已使用年限
        if (asset.getStartUseDate() != null) {
            long usedYears = ChronoUnit.YEARS.between(asset.getStartUseDate(), LocalDate.now());
            vo.setUsedYears((int) usedYears);

            // 判断是否超期服役
            if (asset.getUsefulLife() != null) {
                vo.setOverdue(usedYears > asset.getUsefulLife());
            }
        }

        // 判断质保是否即将到期（30天内）
        if (asset.getWarrantyEndDate() != null) {
            long daysToExpiry = ChronoUnit.DAYS.between(LocalDate.now(), asset.getWarrantyEndDate());
            vo.setWarrantyExpiring(daysToExpiry >= 0 && daysToExpiry <= 30);
        }

        return vo;
    }
}
