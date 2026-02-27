package com.eam.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.eam.common.core.PageResult;
import com.eam.system.domain.SysConfig;

/**
 * 系统配置 Service接口
 */
public interface ISysConfigService extends IService<SysConfig> {

    PageResult<SysConfig> selectConfigPage(int pageNum, int pageSize, String configName);

    /**
     * 根据配置键名获取配置值
     * 这是最常用的方法，通过Key获取Value
     *
     * @param configKey 配置键名
     * @return 配置值
     */
    String getConfigValueByKey(String configKey);

    void addConfig(SysConfig config);

    void updateConfig(SysConfig config);

    void deleteConfig(Long configId);
}
