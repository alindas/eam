package com.eam.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.eam.common.core.PageResult;
import com.eam.common.exception.BusinessException;
import com.eam.system.domain.BaseSupplier;
import com.eam.system.dto.SupplierDTO;
import com.eam.system.mapper.BaseSupplierMapper;
import com.eam.system.service.IBaseSupplierService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * 供应商管理 Service 实现类
 *
 * 【实现类结构回顾】
 * 1. extends ServiceImpl<Mapper, Entity>：继承 MyBatis Plus 提供的通用实现
 * 2. implements IXxxService：实现自定义的业务接口
 * 3. @Service：标记为 Spring 管理的 Bean（服务层组件）
 * 4. @RequiredArgsConstructor：Lombok 注解，自动生成构造器注入
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class BaseSupplierServiceImpl extends ServiceImpl<BaseSupplierMapper, BaseSupplier>
        implements IBaseSupplierService {

    /**
     * 注入 Mapper（通过 @RequiredArgsConstructor 构造器注入）
     *
     * 【为什么用 private final？】
     * - private：只在本类内使用
     * - final：表示注入后不可变，保证线程安全
     * 配合 @RequiredArgsConstructor，Lombok 会自动生成带参构造器。
     */
    private final BaseSupplierMapper supplierMapper;

    @Override
    public PageResult<BaseSupplier> selectSupplierPage(SupplierDTO dto) {
        // 创建分页对象（页码, 每页条数）
        Page<BaseSupplier> page = new Page<>(dto.getPageNum(), dto.getPageSize());

        // 构建查询条件
        LambdaQueryWrapper<BaseSupplier> queryWrapper = new LambdaQueryWrapper<>();

        /*
         * 【条件查询的链式写法】
         * .like(condition, column, value) → 当 condition 为 true 时，添加 LIKE '%value%' 条件
         * .eq(condition, column, value)   → 当 condition 为 true 时，添加 = value 条件
         *
         * StringUtils.hasText(str)：判断字符串不为 null 且不为空白
         */
        queryWrapper.like(StringUtils.hasText(dto.getSupplierName()), BaseSupplier::getSupplierName, dto.getSupplierName());
        queryWrapper.like(StringUtils.hasText(dto.getSupplierCode()), BaseSupplier::getSupplierCode, dto.getSupplierCode());
        queryWrapper.eq(StringUtils.hasText(dto.getSupplierType()), BaseSupplier::getSupplierType, dto.getSupplierType());
        queryWrapper.eq(StringUtils.hasText(dto.getCreditLevel()), BaseSupplier::getCreditLevel, dto.getCreditLevel());
        queryWrapper.eq(StringUtils.hasText(dto.getStatus()), BaseSupplier::getStatus, dto.getStatus());
        queryWrapper.orderByDesc(BaseSupplier::getCreateTime);

        // 执行分页查询
        Page<BaseSupplier> resultPage = supplierMapper.selectPage(page, queryWrapper);
        return PageResult.of(resultPage.getTotal(), resultPage.getRecords());
    }

    @Override
    public BaseSupplier selectSupplierById(Long supplierId) {
        return supplierMapper.selectById(supplierId);
    }

    @Override
    public void addSupplier(SupplierDTO dto) {
        // 检查编码是否已存在（唯一性校验）
        LambdaQueryWrapper<BaseSupplier> checkWrapper = new LambdaQueryWrapper<>();
        checkWrapper.eq(BaseSupplier::getSupplierCode, dto.getSupplierCode());
        if (supplierMapper.selectCount(checkWrapper) > 0) {
            throw new BusinessException("供应商编码已存在：" + dto.getSupplierCode());
        }

        // DTO → Entity 属性拷贝
        BaseSupplier supplier = new BaseSupplier();
        BeanUtils.copyProperties(dto, supplier);

        supplierMapper.insert(supplier);
        log.info("新增供应商：{}", supplier.getSupplierName());
    }

    @Override
    public void updateSupplier(SupplierDTO dto) {
        BaseSupplier existing = supplierMapper.selectById(dto.getSupplierId());
        if (existing == null) {
            throw new BusinessException("供应商不存在");
        }

        BeanUtils.copyProperties(dto, existing);
        supplierMapper.updateById(existing);
        log.info("修改供应商：{}", existing.getSupplierName());
    }

    @Override
    public void deleteSupplier(Long supplierId) {
        supplierMapper.deleteById(supplierId);
    }

    @Override
    public void deleteSupplierByIds(List<Long> supplierIds) {
        supplierMapper.deleteBatchIds(supplierIds);
    }
}
