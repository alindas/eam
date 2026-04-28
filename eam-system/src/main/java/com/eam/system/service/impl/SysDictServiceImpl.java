package com.eam.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.eam.common.constant.Constants;
import com.eam.common.core.PageResult;
import com.eam.common.exception.BusinessException;
import com.eam.system.domain.SysDictData;
import com.eam.system.domain.SysDictType;
import com.eam.system.dto.DictDataDTO;
import com.eam.system.dto.DictTypeDTO;
import com.eam.system.mapper.SysDictDataMapper;
import com.eam.system.mapper.SysDictTypeMapper;
import com.eam.system.service.ISysDictService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * 字典管理 Service实现类
 *
 * 字典数据会缓存到Redis中，提高查询性能。
 * 增删改操作会清除对应的缓存。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SysDictServiceImpl extends ServiceImpl<SysDictTypeMapper, SysDictType> implements ISysDictService {

    private final SysDictTypeMapper dictTypeMapper;
    private final SysDictDataMapper dictDataMapper;
    private final RedisTemplate<String, Object> redisTemplate;

    // ===== 字典类型相关 =====

    @Override
    public PageResult<SysDictType> selectDictTypePage(DictTypeDTO dictTypeDTO) {
        Page<SysDictType> page = new Page<>(dictTypeDTO.getPageNum(), dictTypeDTO.getPageSize());

        LambdaQueryWrapper<SysDictType> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.like(StringUtils.hasText(dictTypeDTO.getDictName()), SysDictType::getDictName, dictTypeDTO.getDictName());
        queryWrapper.like(StringUtils.hasText(dictTypeDTO.getDictType()), SysDictType::getDictType, dictTypeDTO.getDictType());
        queryWrapper.eq(StringUtils.hasText(dictTypeDTO.getStatus()), SysDictType::getStatus, dictTypeDTO.getStatus());
        queryWrapper.orderByAsc(SysDictType::getDictId);

        Page<SysDictType> resultPage = dictTypeMapper.selectPage(page, queryWrapper);
        return PageResult.of(resultPage.getTotal(), resultPage.getRecords());
    }

    @Override
    public void addDictType(DictTypeDTO dictTypeDTO) {
        // 检查字典类型编码唯一性
        LambdaQueryWrapper<SysDictType> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(SysDictType::getDictType, dictTypeDTO.getDictType());
        if (dictTypeMapper.selectCount(queryWrapper) > 0) {
            throw new BusinessException("字典类型'" + dictTypeDTO.getDictType() + "'已存在");
        }

        SysDictType dictType = new SysDictType();
        BeanUtils.copyProperties(dictTypeDTO, dictType);
        dictTypeMapper.insert(dictType);
    }

    @Override
    public void updateDictType(DictTypeDTO dictTypeDTO) {
        SysDictType dictType = new SysDictType();
        BeanUtils.copyProperties(dictTypeDTO, dictType);
        dictTypeMapper.updateById(dictType);
        // 清除缓存
        redisTemplate.delete(Constants.REDIS_DICT_PREFIX + dictTypeDTO.getDictType());
    }

    @Override
    public void deleteDictType(Long dictId) {
        SysDictType dictType = dictTypeMapper.selectById(dictId);
        if (dictType != null) {
            dictTypeMapper.deleteById(dictId);
            // 同时删除该类型下的所有字典数据
            LambdaQueryWrapper<SysDictData> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(SysDictData::getDictType, dictType.getDictType());
            dictDataMapper.delete(queryWrapper);
            // 清除缓存
            redisTemplate.delete(Constants.REDIS_DICT_PREFIX + dictType.getDictType());
        }
    }

    // ===== 字典数据相关 =====

    /**
     * 根据字典类型获取字典数据
     * 优先从Redis缓存读取，缓存没有则查数据库并回写缓存
     */
    @Override
    @SuppressWarnings("unchecked")
    public List<SysDictData> selectDictDataByType(String dictType) {
        // 1. 尝试从Redis缓存获取
        String redisKey = Constants.REDIS_DICT_PREFIX + dictType;
        Object cached = redisTemplate.opsForValue().get(redisKey);
        if (cached != null) {
            return (List<SysDictData>) cached;
        }

        // 2. 缓存未命中，查数据库
        LambdaQueryWrapper<SysDictData> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(SysDictData::getDictType, dictType);
        queryWrapper.eq(SysDictData::getStatus, "0");
        queryWrapper.orderByAsc(SysDictData::getDictSort);
        List<SysDictData> dataList = dictDataMapper.selectList(queryWrapper);

        // 3. 写入Redis缓存（避免缓存空列表导致缓存穿透）
        if (!dataList.isEmpty()) {
            redisTemplate.opsForValue().set(redisKey, dataList);
        }

        return dataList;
    }

    @Override
    public void addDictData(DictDataDTO dictDataDTO) {
        SysDictData dictData = new SysDictData();
        BeanUtils.copyProperties(dictDataDTO, dictData);
        dictDataMapper.insert(dictData);
        // 清除缓存，下次查询会重新加载
        redisTemplate.delete(Constants.REDIS_DICT_PREFIX + dictDataDTO.getDictType());
    }

    @Override
    public void updateDictData(DictDataDTO dictDataDTO) {
        SysDictData dictData = new SysDictData();
        BeanUtils.copyProperties(dictDataDTO, dictData);
        dictDataMapper.updateById(dictData);
        redisTemplate.delete(Constants.REDIS_DICT_PREFIX + dictDataDTO.getDictType());
    }

    @Override
    public void deleteDictData(Long dictCode) {
        SysDictData dictData = dictDataMapper.selectById(dictCode);
        if (dictData != null) {
            dictDataMapper.deleteById(dictCode);
            redisTemplate.delete(Constants.REDIS_DICT_PREFIX + dictData.getDictType());
        }
    }
}
