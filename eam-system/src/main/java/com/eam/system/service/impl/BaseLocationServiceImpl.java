package com.eam.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.eam.common.exception.BusinessException;
import com.eam.system.domain.BaseLocation;
import com.eam.system.dto.LocationDTO;
import com.eam.system.mapper.BaseLocationMapper;
import com.eam.system.service.IBaseLocationService;
import com.eam.system.vo.LocationTreeVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 位置管理 Service 实现类
 *
 * 【树形数据的构建算法】
 * 本类的核心难点在于 selectLocationTree() 方法。
 * 它需要将数据库中的平铺记录（列表）转换为嵌套的树形结构。
 *
 * 【算法步骤】
 * 1. 一次性查询所有位置记录
 * 2. 将记录按 parentId 分组（使用 Map<Long, List<VO>>）
 * 3. 从顶级节点（parentId=0）开始，递归构建子节点
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class BaseLocationServiceImpl extends ServiceImpl<BaseLocationMapper, BaseLocation>
        implements IBaseLocationService {

    private final BaseLocationMapper locationMapper;

    /**
     * 查询位置树形结构
     *
     * 【Stream API 和 Collectors.groupingBy 的用法详解】
     *
     * stream() → 将列表转为流，可以进行链式操作
     * map(LocationTreeVO::fromEntity) → 将每个 Entity 转换为 VO
     * collect(Collectors.groupingBy(LocationTreeVO::getParentId))
     *   → 按 parentId 分组，结果是 Map<Long, List<LocationTreeVO>>
     *   → 例如：{0: [厂区A, 厂区B], 100: [车间1, 车间2]}
     *
     * 然后从 parentId=0 的节点开始，递归构建树。
     */
    @Override
    public List<LocationTreeVO> selectLocationTree() {
        // 1. 查询所有位置（一次性加载）
        LambdaQueryWrapper<BaseLocation> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.orderByAsc(BaseLocation::getSortOrder);
        List<BaseLocation> allLocations = locationMapper.selectList(queryWrapper);

        // 2. 转换为 VO 并按 parentId 分组
        Map<Long, List<LocationTreeVO>> parentMap = allLocations.stream()
                .map(LocationTreeVO::fromEntity)
                .collect(Collectors.groupingBy(LocationTreeVO::getParentId));

        // 3. 构建树形结构（从顶级节点开始）
        return buildTree(parentMap, 0L);
    }

    /**
     * 递归构建树形结构
     *
     * 【递归算法说明】
     * 递归（Recursion）是一种方法调用自身的编程技巧。
     * 在树形数据中非常常用：
     * 1. 取出当前层级的所有节点
     * 2. 对每个节点，递归查找它的子节点
     * 3. 当没有子节点时，递归终止（返回空列表）
     *
     * @param parentMap 按父ID分组的Map
     * @param parentId  当前要构建的父ID
     * @return 该父ID下的所有子节点（含子节点的子节点）
     */
    private List<LocationTreeVO> buildTree(Map<Long, List<LocationTreeVO>> parentMap, Long parentId) {
        // 获取当前 parentId 下的所有直接子节点
        List<LocationTreeVO> children = parentMap.getOrDefault(parentId, new ArrayList<>());

        // 对每个子节点，递归构建它的子节点列表
        for (LocationTreeVO child : children) {
            child.setChildren(buildTree(parentMap, child.getLocationId()));
        }

        return children;
    }

    @Override
    public List<BaseLocation> selectLocationList(LocationDTO dto) {
        LambdaQueryWrapper<BaseLocation> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.like(StringUtils.hasText(dto.getLocationName()), BaseLocation::getLocationName, dto.getLocationName());
        queryWrapper.eq(StringUtils.hasText(dto.getLocationType()), BaseLocation::getLocationType, dto.getLocationType());
        queryWrapper.eq(StringUtils.hasText(dto.getStatus()), BaseLocation::getStatus, dto.getStatus());
        if (dto.getParentId() != null) {
            queryWrapper.eq(BaseLocation::getParentId, dto.getParentId());
        }
        queryWrapper.orderByAsc(BaseLocation::getSortOrder);
        return locationMapper.selectList(queryWrapper);
    }

    @Override
    public BaseLocation selectLocationById(Long locationId) {
        return locationMapper.selectById(locationId);
    }

    @Override
    public void addLocation(LocationDTO dto) {
        // 编码唯一性校验
        LambdaQueryWrapper<BaseLocation> checkWrapper = new LambdaQueryWrapper<>();
        checkWrapper.eq(BaseLocation::getLocationCode, dto.getLocationCode());
        if (locationMapper.selectCount(checkWrapper) > 0) {
            throw new BusinessException("位置编码已存在：" + dto.getLocationCode());
        }

        BaseLocation location = new BaseLocation();
        BeanUtils.copyProperties(dto, location);

        // 如果没有指定父节点，默认为顶级
        if (location.getParentId() == null) {
            location.setParentId(0L);
        }

        locationMapper.insert(location);
        log.info("新增位置：{}", location.getLocationName());
    }

    @Override
    public void updateLocation(LocationDTO dto) {
        BaseLocation existing = locationMapper.selectById(dto.getLocationId());
        if (existing == null) {
            throw new BusinessException("位置不存在");
        }

        // 防止将自己设为自己的父节点（死循环）
        if (dto.getParentId() != null && dto.getParentId().equals(dto.getLocationId())) {
            throw new BusinessException("不能将自己设为父位置");
        }

        BeanUtils.copyProperties(dto, existing);
        locationMapper.updateById(existing);
        log.info("修改位置：{}", existing.getLocationName());
    }

    @Override
    public void deleteLocation(Long locationId) {
        // 检查是否有子位置，有子位置不允许直接删除
        LambdaQueryWrapper<BaseLocation> childWrapper = new LambdaQueryWrapper<>();
        childWrapper.eq(BaseLocation::getParentId, locationId);
        if (locationMapper.selectCount(childWrapper) > 0) {
            throw new BusinessException("该位置下存在子位置，不能直接删除");
        }

        locationMapper.deleteById(locationId);
    }
}
