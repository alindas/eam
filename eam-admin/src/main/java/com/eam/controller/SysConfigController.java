package com.eam.controller;

import com.eam.common.annotation.Log;
import com.eam.common.constant.Constants;
import com.eam.common.core.PageResult;
import com.eam.common.core.Result;
import com.eam.system.domain.SysConfig;
import com.eam.system.service.ISysConfigService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * 系统配置控制器
 */
@RestController
@RequestMapping("/system/config")
@RequiredArgsConstructor
public class SysConfigController {

    private final ISysConfigService configService;

    /** 分页查询系统配置 */
    @GetMapping("/list")
    @PreAuthorize("hasAuthority('system:config:list')")
    public Result<PageResult<SysConfig>> list(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String configName) {
        PageResult<SysConfig> pageResult = configService.selectConfigPage(pageNum, pageSize, configName);
        return Result.success(pageResult);
    }

    /**
     * 根据配置Key获取配置值
     *
     * 【@RequestParam 注解】
     * 从URL查询参数中提取值。
     * /configValue?key=sys.upload.path → configKey = "sys.upload.path"
     *
     * 与@PathVariable的区别：
     * - @PathVariable：从URL路径中取值 /user/{id}
     * - @RequestParam：从URL参数中取值 /user?id=1
     */
    @GetMapping("/configValue")
    public Result<String> getConfigValue(@RequestParam String key) {
        String value = configService.getConfigValueByKey(key);
        return Result.success(value);
    }

    /** 新增系统配置 */
    @PostMapping
    @PreAuthorize("hasAuthority('system:config:add')")
    @Log(title = "系统配置", businessType = Constants.BUSINESS_TYPE_INSERT)
    public Result<Void> add(@RequestBody SysConfig config) {
        configService.addConfig(config);
        return Result.successMsg("新增配置成功");
    }

    /** 修改系统配置 */
    @PutMapping
    @PreAuthorize("hasAuthority('system:config:edit')")
    @Log(title = "系统配置", businessType = Constants.BUSINESS_TYPE_UPDATE)
    public Result<Void> edit(@RequestBody SysConfig config) {
        configService.updateConfig(config);
        return Result.successMsg("修改配置成功");
    }

    /** 删除系统配置 */
    @DeleteMapping("/{configId}")
    @PreAuthorize("hasAuthority('system:config:remove')")
    @Log(title = "系统配置", businessType = Constants.BUSINESS_TYPE_DELETE)
    public Result<Void> remove(@PathVariable Long configId) {
        configService.deleteConfig(configId);
        return Result.successMsg("删除配置成功");
    }
}
