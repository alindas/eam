package com.eam.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.eam.common.core.PageResult;
import com.eam.common.exception.BusinessException;
import com.eam.system.domain.BaseSparePart;
import com.eam.system.dto.SparePartDTO;
import com.eam.system.mapper.BaseSparePartMapper;
import com.eam.system.service.IBaseSparePartService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * 备件管理 Service 实现类
 *
 * 【备件管理的核心业务】
 * 除了基础的增删改查，本服务还包含：
 * 1. 入库操作（stockIn）：增加库存
 * 2. 出库操作（stockOut）：减少库存，需要检查库存是否充足
 * 3. 低库存查询（selectLowStockParts）：用于预警
 *
 * 【库存操作的事务安全】
 * 入库和出库操作使用 @Transactional 保证事务安全。
 * 在高并发场景下，还需要考虑乐观锁或悲观锁防止超卖。
 * 本项目作为入门级项目，暂不引入锁机制。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class BaseSparePartServiceImpl extends ServiceImpl<BaseSparePartMapper, BaseSparePart>
        implements IBaseSparePartService {

    private final BaseSparePartMapper sparePartMapper;

    @Override
    public PageResult<BaseSparePart> selectSparePartPage(SparePartDTO dto) {
        Page<BaseSparePart> page = new Page<>(dto.getPageNum(), dto.getPageSize());

        LambdaQueryWrapper<BaseSparePart> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.like(StringUtils.hasText(dto.getPartName()), BaseSparePart::getPartName, dto.getPartName());
        queryWrapper.like(StringUtils.hasText(dto.getPartCode()), BaseSparePart::getPartCode, dto.getPartCode());
        queryWrapper.eq(StringUtils.hasText(dto.getPartCategory()), BaseSparePart::getPartCategory, dto.getPartCategory());
        queryWrapper.eq(StringUtils.hasText(dto.getStatus()), BaseSparePart::getStatus, dto.getStatus());
        queryWrapper.orderByDesc(BaseSparePart::getCreateTime);

        Page<BaseSparePart> resultPage = sparePartMapper.selectPage(page, queryWrapper);
        return PageResult.of(resultPage.getTotal(), resultPage.getRecords());
    }

    @Override
    public BaseSparePart selectSparePartById(Long partId) {
        return sparePartMapper.selectById(partId);
    }

    @Override
    public void addSparePart(SparePartDTO dto) {
        // 编码唯一性校验
        LambdaQueryWrapper<BaseSparePart> checkWrapper = new LambdaQueryWrapper<>();
        checkWrapper.eq(BaseSparePart::getPartCode, dto.getPartCode());
        if (sparePartMapper.selectCount(checkWrapper) > 0) {
            throw new BusinessException("备件编码已存在：" + dto.getPartCode());
        }

        BaseSparePart sparePart = new BaseSparePart();
        BeanUtils.copyProperties(dto, sparePart);
        sparePartMapper.insert(sparePart);
        log.info("新增备件：{}", sparePart.getPartName());
    }

    @Override
    public void updateSparePart(SparePartDTO dto) {
        BaseSparePart existing = sparePartMapper.selectById(dto.getPartId());
        if (existing == null) {
            throw new BusinessException("备件不存在");
        }

        BeanUtils.copyProperties(dto, existing);
        sparePartMapper.updateById(existing);
        log.info("修改备件：{}", existing.getPartName());
    }

    @Override
    public void deleteSparePart(Long partId) {
        sparePartMapper.deleteById(partId);
    }

    @Override
    public void deleteSparePartByIds(List<Long> partIds) {
        sparePartMapper.deleteBatchIds(partIds);
    }

    /**
     * 备件入库
     *
     * 【入库流程】
     * 1. 查询备件是否存在
     * 2. 验证入库数量（必须 > 0）
     * 3. 累加库存数量
     * 4. 检查是否超过最高库存（仅警告，不阻止）
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void stockIn(Long partId, Integer quantity) {
        // 参数校验
        if (quantity == null || quantity <= 0) {
            throw new BusinessException("入库数量必须大于0");
        }

        BaseSparePart sparePart = sparePartMapper.selectById(partId);
        if (sparePart == null) {
            throw new BusinessException("备件不存在");
        }

        // 累加库存
        int newStock = sparePart.getStockQuantity() + quantity;
        sparePart.setStockQuantity(newStock);
        sparePartMapper.updateById(sparePart);

        // 超过最高库存时记录警告日志（不阻止入库）
        if (newStock > sparePart.getMaxStock()) {
            log.warn("备件[{}]库存({})已超过最高库存({})", sparePart.getPartName(), newStock, sparePart.getMaxStock());
        }

        log.info("备件入库：{} 入库数量：{} 当前库存：{}", sparePart.getPartName(), quantity, newStock);
    }

    /**
     * 备件出库
     *
     * 【出库流程】
     * 1. 查询备件是否存在
     * 2. 验证出库数量（必须 > 0）
     * 3. 检查库存是否充足（不足则拒绝出库）
     * 4. 扣减库存数量
     * 5. 如果扣减后低于安全库存，记录警告日志
     *
     * 【@Transactional 注解回顾】
     * rollbackFor = Exception.class → 遇到任何异常都回滚事务
     * 如果出库过程中发生异常，库存数量不会被修改（回滚到修改前的状态）
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void stockOut(Long partId, Integer quantity) {
        if (quantity == null || quantity <= 0) {
            throw new BusinessException("出库数量必须大于0");
        }

        BaseSparePart sparePart = sparePartMapper.selectById(partId);
        if (sparePart == null) {
            throw new BusinessException("备件不存在");
        }

        // 检查库存是否充足
        if (sparePart.getStockQuantity() < quantity) {
            throw new BusinessException("库存不足，当前库存：" + sparePart.getStockQuantity() + "，申请出库：" + quantity);
        }

        // 扣减库存
        int newStock = sparePart.getStockQuantity() - quantity;
        sparePart.setStockQuantity(newStock);
        sparePartMapper.updateById(sparePart);

        // 低于安全库存时记录警告
        if (newStock < sparePart.getMinStock()) {
            log.warn("备件[{}]库存({})已低于安全库存({})，请及时补货！",
                    sparePart.getPartName(), newStock, sparePart.getMinStock());
        }

        log.info("备件出库：{} 出库数量：{} 当前库存：{}", sparePart.getPartName(), quantity, newStock);
    }

    @Override
    public List<BaseSparePart> selectLowStockParts() {
        return sparePartMapper.selectLowStockParts();
    }
}
