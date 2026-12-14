package com.yshan.push.controller.api;

import com.yshan.common.core.util.R;
import com.yshan.common.security.annotation.Inner;
import com.yshan.push.service.app.PlanAppService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * App 只读套餐目录。需登录，不使用管理端权限（如 push_plan_view）。
 * 经网关完整地址：http://127.0.0.1:9999/push/plans
 */
@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/plans")
@Tag(description = "plans", name = "App套餐目录")
@SecurityRequirement(name = HttpHeaders.AUTHORIZATION)
public class PlanAppController {

    private final PlanAppService planAppService;

    @Inner(value = false)
    @Operation(summary = "只读套餐目录，返回启用中套餐数组，无分页；无数据时为空数组")
    @GetMapping
    public R list() {
        try {
            return R.ok(planAppService.listCatalog());
        } catch (IllegalArgumentException | IllegalStateException e) {
            return AppApiSupport.failOnBusiness(e);
        }
    }
}
