package com.eam.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.eam.common.constant.Constants;
import com.eam.common.core.PageResult;
import com.eam.common.exception.BusinessException;
import com.eam.system.domain.SysConfig;
import com.eam.system.mapper.SysConfigMapper;
import com.eam.system.service.ISysConfigService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 系统配置 Service实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SysConfigServiceImpl extends ServiceImpl<SysConfigMapper, SysConfig> implements ISysConfigService {

    private final SysConfigMapper configMapper;
    private final RedisTemplate<String, Object> redisTemplate;

    @Override
    public PageResult<SysConfig> selectConfigPage(int pageNum, int pageSize, String configName) {
        Page<SysConfig> page = new Page<>(pageNum, pageSize);

        LambdaQueryWrapper<SysConfig> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.like(StringUtils.hasText(configName), SysConfig::getConfigName, configName);
        queryWrapper.orderByAsc(SysConfig::getConfigId);

        Page<SysConfig> resultPage = configMapper.selectPage(page, queryWrapper);
        return PageResult.of(resultPage.getTotal(), resultPage.getRecords());
    }

    /**
     * 根据配置键名获取配置值
     * 优先从Redis读取
     */
    @Override
    public String getConfigValueByKey(String configKey) {
        String redisKey = Constants.REDIS_CONFIG_PREFIX + configKey;
        Object cached = redisTemplate.opsForValue().get(redisKey);
        if (cached != null) {
            return cached.toString();
        }

        LambdaQueryWrapper<SysConfig> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(SysConfig::getConfigKey, configKey);
        SysConfig config = configMapper.selectOne(queryWrapper);

        if (config != null) {
            redisTemplate.opsForValue().set(redisKey, config.getConfigValue());
            return config.getConfigValue();
        }
        return null;
    }

    @Override
    public void addConfig(SysConfig config) {
        LambdaQueryWrapper<SysConfig> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(SysConfig::getConfigKey, config.getConfigKey());
        if (configMapper.selectCount(queryWrapper) > 0) {
            throw new BusinessException("配置键名'" + config.getConfigKey() + "'已存在");
        }
        configMapper.insert(config);
    }

    @Override
    public void updateConfig(SysConfig config) {
        configMapper.updateById(config);
        redisTemplate.delete(Constants.REDIS_CONFIG_PREFIX + config.getConfigKey());
    }

    @Override
    public void deleteConfig(Long configId) {
        SysConfig config = configMapper.selectById(configId);
        if (config != null) {
            if ("Y".equals(config.getConfigType())) {
                throw new BusinessException("内置配置不允许删除");
            }
            configMapper.deleteById(configId);
            redisTemplate.delete(Constants.REDIS_CONFIG_PREFIX + config.getConfigKey());
        }
    }
}
