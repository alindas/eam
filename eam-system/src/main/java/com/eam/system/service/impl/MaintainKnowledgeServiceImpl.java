package com.eam.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.eam.common.core.PageResult;
import com.eam.common.exception.BusinessException;
import com.eam.system.domain.MaintainKnowledge;
import com.eam.system.dto.MaintainKnowledgeDTO;
import com.eam.system.mapper.MaintainKnowledgeMapper;
import com.eam.system.service.IMaintainKnowledgeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * 维修知识库 Service 实现类
 *
 * 【知识库的搜索实现】
 * 本服务的亮点是 keyword 全文搜索功能。
 * 当用户输入一个关键词时，会同时在 title、faultSymptom、solution 三个字段中搜索。
 *
 * 【SQL 角度的实现】
 * keyword = "电机" 时，生成的 SQL 大致为：
 * WHERE (title LIKE '%电机%' OR fault_symptom LIKE '%电机%' OR solution LIKE '%电机%')
 *
 * 【MyBatis Plus 的 and(wrapper) 用法】
 * 需要使用 .and(w -> w.like().or().like().or().like()) 来生成带括号的 OR 条件。
 * 如果直接用 .like().or().like()，会影响其他 AND 条件的逻辑。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MaintainKnowledgeServiceImpl extends ServiceImpl<MaintainKnowledgeMapper, MaintainKnowledge>
        implements IMaintainKnowledgeService {

    private final MaintainKnowledgeMapper knowledgeMapper;

    @Override
    public PageResult<MaintainKnowledge> selectKnowledgePage(MaintainKnowledgeDTO dto) {
        Page<MaintainKnowledge> page = new Page<>(dto.getPageNum(), dto.getPageSize());

        LambdaQueryWrapper<MaintainKnowledge> queryWrapper = new LambdaQueryWrapper<>();

        // 精确条件过滤
        queryWrapper.eq(StringUtils.hasText(dto.getFaultType()), MaintainKnowledge::getFaultType, dto.getFaultType());
        queryWrapper.eq(StringUtils.hasText(dto.getAssetCategory()), MaintainKnowledge::getAssetCategory, dto.getAssetCategory());
        queryWrapper.eq(StringUtils.hasText(dto.getDifficulty()), MaintainKnowledge::getDifficulty, dto.getDifficulty());
        queryWrapper.eq(StringUtils.hasText(dto.getStatus()), MaintainKnowledge::getStatus, dto.getStatus());

        /*
         * 【关键词搜索的实现】
         * 使用 .and() 包裹多个 OR 条件，确保 SQL 逻辑正确。
         *
         * 不用 .and() 的错误写法（会影响其他条件）：
         *   queryWrapper.like(title).or().like(symptom).or().like(solution)
         * 生成：WHERE fault_type=? AND title LIKE ? OR symptom LIKE ? OR solution LIKE ?
         * → OR 会打破前面的 AND 逻辑！
         *
         * 使用 .and() 的正确写法：
         *   queryWrapper.and(w -> w.like(title).or().like(symptom).or().like(solution))
         * 生成：WHERE fault_type=? AND (title LIKE ? OR symptom LIKE ? OR solution LIKE ?)
         * → 括号保护了 OR 的范围
         */
        if (StringUtils.hasText(dto.getKeyword())) {
            queryWrapper.and(w -> w
                    .like(MaintainKnowledge::getTitle, dto.getKeyword())
                    .or()
                    .like(MaintainKnowledge::getFaultSymptom, dto.getKeyword())
                    .or()
                    .like(MaintainKnowledge::getSolution, dto.getKeyword())
            );
        }

        // 按查看次数降序排列（热门知识排前面）
        queryWrapper.orderByDesc(MaintainKnowledge::getViewCount);

        Page<MaintainKnowledge> resultPage = knowledgeMapper.selectPage(page, queryWrapper);
        return PageResult.of(resultPage.getTotal(), resultPage.getRecords());
    }

    /**
     * 查看知识详情（同时增加浏览量）
     *
     * 【浏览量统计的简单实现】
     * 每次查看详情时，viewCount + 1。
     * 注意：在高并发场景下，直接 +1 可能有并发问题。
     * 优化方案：可以先缓存到 Redis，定期批量更新到数据库。
     */
    @Override
    public MaintainKnowledge selectKnowledgeById(Long knowledgeId) {
        MaintainKnowledge knowledge = knowledgeMapper.selectById(knowledgeId);
        if (knowledge != null) {
            // 浏览量 +1
            knowledge.setViewCount(knowledge.getViewCount() + 1);
            knowledgeMapper.updateById(knowledge);
        }
        return knowledge;
    }

    @Override
    public void addKnowledge(MaintainKnowledgeDTO dto) {
        MaintainKnowledge knowledge = new MaintainKnowledge();
        BeanUtils.copyProperties(dto, knowledge);
        knowledge.setViewCount(0);
        knowledge.setLikeCount(0);
        knowledgeMapper.insert(knowledge);
        log.info("新增维修知识：{}", knowledge.getTitle());
    }

    @Override
    public void updateKnowledge(MaintainKnowledgeDTO dto) {
        MaintainKnowledge existing = knowledgeMapper.selectById(dto.getKnowledgeId());
        if (existing == null) {
            throw new BusinessException("知识不存在");
        }

        BeanUtils.copyProperties(dto, existing);
        knowledgeMapper.updateById(existing);
        log.info("修改维修知识：{}", existing.getTitle());
    }

    @Override
    public void deleteKnowledge(Long knowledgeId) {
        knowledgeMapper.deleteById(knowledgeId);
    }

    @Override
    public void deleteKnowledgeByIds(List<Long> knowledgeIds) {
        knowledgeMapper.deleteBatchIds(knowledgeIds);
    }

    /**
     * 点赞知识
     *
     * 【点赞的简单实现】
     * likeCount + 1，没有做用户去重（即同一用户可重复点赞）。
     * 如果需要去重，可以增加一张 "用户-知识-点赞" 关联表。
     */
    @Override
    public void likeKnowledge(Long knowledgeId) {
        MaintainKnowledge knowledge = knowledgeMapper.selectById(knowledgeId);
        if (knowledge == null) {
            throw new BusinessException("知识不存在");
        }
        knowledge.setLikeCount(knowledge.getLikeCount() + 1);
        knowledgeMapper.updateById(knowledge);
    }
}
