package com.yshan.push.controller.api;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yshan.common.core.util.R;
import com.yshan.push.dto.app.AiConfigDTO;
import com.yshan.push.service.app.AiAppService;
import com.yshan.push.service.app.MineAppService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 我的：资料、会员、配额、订阅、作品池、已发布、绑定。积分只读。
 */
@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/mine")
@Tag(description = "mine", name = "我的")
@SecurityRequirement(name = HttpHeaders.AUTHORIZATION)
public class MineAppController {

    private final MineAppService mineAppService;
    private final AiAppService aiAppService;

    @Operation(summary = "我的资料、会员与本月配额")
    @GetMapping("/profile")
    public R profile() {
        try {
            return R.ok(mineAppService.profile());
        } catch (IllegalArgumentException | IllegalStateException e) {
            return R.failed(e.getMessage());
        }
    }

    @Operation(summary = "我的订阅")
    @GetMapping("/subscription")
    public R subscription() {
        try {
            return R.ok(mineAppService.subscription());
        } catch (IllegalArgumentException | IllegalStateException e) {
            return R.failed(e.getMessage());
        }
    }

    @Operation(summary = "本月配额")
    @GetMapping("/quota")
    public R quota() {
        try {
            return R.ok(mineAppService.quota());
        } catch (IllegalArgumentException | IllegalStateException e) {
            return R.failed(e.getMessage());
        }
    }

    @Operation(summary = "已选中未创作的作品池")
    @GetMapping("/pool/page")
    public R pool(Page page) {
        try {
            return R.ok(mineAppService.selectedUncreated(page));
        } catch (IllegalArgumentException | IllegalStateException e) {
            return R.failed(e.getMessage());
        }
    }

    @Operation(summary = "我发布的作品")
    @GetMapping("/published/page")
    public R published(Page page) {
        try {
            return R.ok(mineAppService.myPublished(page));
        } catch (IllegalArgumentException | IllegalStateException e) {
            return R.failed(e.getMessage());
        }
    }

    @Operation(summary = "我的平台绑定，不含令牌")
    @GetMapping("/bindings")
    public R bindings() {
        try {
            return R.ok(mineAppService.bindings());
        } catch (IllegalArgumentException | IllegalStateException e) {
            return AppApiSupport.failOnBusiness(e);
        }
    }

    @Operation(summary = "读取当前 AI 配置，不含完整密钥")
    @GetMapping("/ai-config")
    public R getAiConfig() {
        try {
            return R.ok(aiAppService.getConfig());
        } catch (IllegalArgumentException | IllegalStateException e) {
            return AppApiSupport.failOnBusiness(e);
        }
    }

    @Operation(summary = "保存当前 AI 配置；用户 Key 只写不读")
    @PutMapping("/ai-config")
    public R saveAiConfig(@RequestBody AiConfigDTO dto) {
        try {
            return R.ok(aiAppService.saveConfig(dto));
        } catch (IllegalArgumentException | IllegalStateException e) {
            return AppApiSupport.failOnBusiness(e);
        }
    }
}
