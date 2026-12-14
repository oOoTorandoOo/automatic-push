package com.yshan.push.controller.api;

import com.yshan.common.core.util.R;
import com.yshan.common.security.annotation.Inner;
import com.yshan.push.service.VariableConfigService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

/**
 * 变量配置表
 *
 * @author Liuzl
 * @date 2025-10-31 22:34:36
 */

@Slf4j
@RestController
@RequestMapping("/config" )
@Tag(description = "config" , name = "变量配置管理" )
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
@SecurityRequirement(name = HttpHeaders.AUTHORIZATION)
public class ConfigController {

    private final VariableConfigService variableConfigService;

    /**
     * 刷新变量缓存
     * @return
     */
    @Operation(summary = "刷新变量缓存", description = "刷新变量缓存")
    @GetMapping("/refresh" )
    public R getVariableConfigPage() {
        variableConfigService.refreshCache();
        return R.ok("刷新成功");
    }

    /**
     * 通过code查询变量配置
     * @param id id
     * @return R
     *
     */
    @Inner(value = false)
    @Operation(summary = "通过id查询", description = "通过id查询")
    @GetMapping("/variable/{code}" )
    public R getById(@PathVariable("code" ) String code) {
        return R.ok(variableConfigService.getByCode(code));
    }
    /**
     * 通过获取审核模式配置
     * @param id id
     * @return R
     */
    @Inner(value = false)
    @Operation(summary = "通过id查询", description = "通过id查询")
    @GetMapping("/getAppModeConfig" )
    public R getAuditVariable() {
        Map<String, String> configMap = new HashMap<>();
        configMap.put("appMode", variableConfigService.getByCode("APP_MODE"));
        configMap.put("appModeVersion", variableConfigService.getByCode("APP_MODE_VERSION"));

        return R.ok(configMap);
    }


}
