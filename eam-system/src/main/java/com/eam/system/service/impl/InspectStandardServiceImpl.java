package com.eam.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.eam.common.core.PageResult;
import com.eam.common.exception.BusinessException;
import com.eam.system.domain.InspectItem;
import com.eam.system.domain.InspectStandard;
import com.eam.system.dto.InspectStandardDTO;
import com.eam.system.mapper.InspectItemMapper;
import com.eam.system.mapper.InspectStandardMapper;
import com.eam.system.service.IInspectStandardService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * 点检标准 Service实现类
 *
 * 管理点检标准和标准下的检查项。
 * 标准是点检的"模板"，检查项是模板中的"具体条目"。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class InspectStandardServiceImpl extends ServiceImpl<InspectStandardMapper, InspectStandard>
        implements IInspectStandardService {

    private final InspectStandardMapper standardMapper;
    private final InspectItemMapper itemMapper;

    @Override
    public PageResult<InspectStandard> selectStandardPage(InspectStandardDTO dto) {
        Page<InspectStandard> page = new Page<>(dto.getPageNum(), dto.getPageSize());
        LambdaQueryWrapper<InspectStandard> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.like(StringUtils.hasText(dto.getStandardName()),
                InspectStandard::getStandardName, dto.getStandardName());
        queryWrapper.eq(StringUtils.hasText(dto.getAssetCategory()),
                InspectStandard::getAssetCategory, dto.getAssetCategory());
        queryWrapper.eq(StringUtils.hasText(dto.getInspectType()),
                InspectStandard::getInspectType, dto.getInspectType());
        queryWrapper.eq(StringUtils.hasText(dto.getStatus()),
                InspectStandard::getStatus, dto.getStatus());
        queryWrapper.orderByDesc(InspectStandard::getCreateTime);

        Page<InspectStandard> resultPage = standardMapper.selectPage(page, queryWrapper);
        return PageResult.of(resultPage.getTotal(), resultPage.getRecords());
    }

    @Override
    public InspectStandard selectStandardById(Long standardId) {
        InspectStandard standard = standardMapper.selectById(standardId);
        if (standard == null) {
            throw new BusinessException("点检标准不存在");
        }
        return standard;
    }

    @Override
    public List<InspectItem> selectItemsByStandardId(Long standardId) {
        return itemMapper.selectByStandardId(standardId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addStandard(InspectStandardDTO dto) {
        // 检查编码唯一性
        LambdaQueryWrapper<InspectStandard> query = new LambdaQueryWrapper<>();
        query.eq(InspectStandard::getStandardCode, dto.getStandardCode());
        if (standardMapper.selectCount(query) > 0) {
            throw new BusinessException("标准编码'" + dto.getStandardCode() + "'已存在");
        }

        InspectStandard standard = new InspectStandard();
        BeanUtils.copyProperties(dto, standard);
        standardMapper.insert(standard);
        log.info("新增点检标准：{}", standard.getStandardCode());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateStandard(InspectStandardDTO dto) {
        InspectStandard existing = standardMapper.selectById(dto.getStandardId());
        if (existing == null) {
            throw new BusinessException("点检标准不存在");
        }
        InspectStandard standard = new InspectStandard();
        BeanUtils.copyProperties(dto, standard);
        standardMapper.updateById(standard);
        log.info("修改点检标准：{}", dto.getStandardId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteStandard(Long standardId) {
        standardMapper.deleteById(standardId);
        log.info("删除点检标准：{}", standardId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addItem(InspectItem item) {
        // 验证标准是否存在
        if (standardMapper.selectById(item.getStandardId()) == null) {
            throw new BusinessException("关联的点检标准不存在");
        }
        itemMapper.insert(item);
        log.info("新增检查项：{}", item.getItemName());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateItem(InspectItem item) {
        itemMapper.updateById(item);
        log.info("修改检查项：{}", item.getItemId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteItem(Long itemId) {
        itemMapper.deleteById(itemId);
        log.info("删除检查项：{}", itemId);
    }
}
