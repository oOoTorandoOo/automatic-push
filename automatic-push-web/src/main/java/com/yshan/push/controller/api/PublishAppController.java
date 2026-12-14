package com.yshan.push.controller.api;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yshan.common.core.util.R;
import com.yshan.common.security.util.SecurityUtils;
import com.yshan.push.dto.app.PublishSubmitDTO;
import com.yshan.push.dto.app.PublishUpdateDTO;
import com.yshan.push.factory.ChannelPlatformFactory;
import com.yshan.push.service.ChannelPlatformService;
import com.yshan.push.service.app.PublishAppService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 发布：队列、预览、定时、重试。确认前不会自动发布。
 */
@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/publish")
@Tag(description = "publish", name = "发布任务")
@SecurityRequirement(name = HttpHeaders.AUTHORIZATION)
public class PublishAppController {

    private final PublishAppService publishAppService;
    private final ChannelPlatformService channelPlatformService;
    private final ChannelPlatformFactory channelPlatformFactory;

    @Operation(summary = "发布列表，tab=unpublished|published|allPlatform|failed|all")
    @GetMapping("/job/list")
    public R page(Page page, @RequestParam(value = "tab", required = false) String tab) {
        try {
            return R.ok(publishAppService.pageJobs(page, tab));
        } catch (IllegalArgumentException | IllegalStateException e) {
            return R.failed(e.getMessage());
        }
    }

    @Operation(summary = "发布详情")
    @GetMapping("/job/{id}")
    public R detail(@PathVariable Integer id) {
        try {
            return R.ok(publishAppService.detail(id));
        } catch (IllegalArgumentException | IllegalStateException e) {
            return R.failed(e.getMessage());
        }
    }

    @Operation(summary = "发布预览，返回展示用标题/正文/公开状态等，不真正发布")
    @GetMapping("/job/{id}/preview")
    public R preview(@PathVariable Integer id) {
        try {
            return R.ok(publishAppService.preview(id));
        } catch (IllegalArgumentException | IllegalStateException e) {
            return R.failed(e.getMessage());
        }
    }

    @Operation(summary = "提交已确认草稿到发布队列，is_public 未传默认为1")
    @PostMapping("/submit")
    public R submit(@RequestBody PublishSubmitDTO dto) {
        try {
            return R.ok(publishAppService.submit(dto));
        } catch (IllegalArgumentException | IllegalStateException e) {
            return R.failed(e.getMessage());
        }
    }

    @Operation(summary = "立即发送：先保存任务，再按选中账号调用第三方平台发帖")
    @PostMapping("/job/{id}/send")
    public R send(@PathVariable Integer id, @RequestBody(required = false) PublishUpdateDTO dto) {
        try {
            return R.ok(publishAppService.send(id, dto));
        } catch (IllegalArgumentException | IllegalStateException e) {
            return R.failed(e.getMessage());
        }
    }

    @Operation(summary = "编辑待发布或失败任务的标题、正文、公开状态、定时时间")
    @PutMapping("/job/{id}")
    public R update(@PathVariable Integer id, @RequestBody PublishUpdateDTO dto) {
        try {
            return R.ok(publishAppService.update(id, dto));
        } catch (IllegalArgumentException | IllegalStateException e) {
            return R.failed(e.getMessage());
        }
    }

    @Operation(summary = "发布失败重试，走官方 API，不伪造成功")
    @PostMapping("/job/{id}/retry")
    public R retry(@PathVariable Integer id) {
        try {
            return R.ok(publishAppService.retry(id));
        } catch (IllegalArgumentException | IllegalStateException e) {
            return R.failed(e.getMessage());
        }
    }

    @Operation(summary = "取消发布任务")
    @PostMapping("/job/{id}/cancel")
    public R cancel(@PathVariable Integer id) {
        try {
            publishAppService.cancel(id);
            return R.ok();
        } catch (IllegalArgumentException | IllegalStateException e) {
            return R.failed(e.getMessage());
        }
    }

    @Operation(summary = "删除发布任务")
    @PostMapping("/job/{id}/delete")
    public R delete(@PathVariable Integer id) {
        try {
            publishAppService.delete(id);
            return R.ok();
        } catch (IllegalArgumentException | IllegalStateException e) {
            return R.failed(e.getMessage());
        }
    }


    @Operation(summary = "发布平台目录（含是否已绑定），code 为小写：x/instagram/toutiao/douyin/xiaohongshu")
    @GetMapping("/platforms")
    public R platforms() {
        try {
            return R.ok(channelPlatformService.listPlatforms());
        } catch (IllegalArgumentException | IllegalStateException e) {
            return AppApiSupport.failOnBusiness(e);
        }
    }

    @Operation(summary = "获取官方授权 URL，返回 authUrl；缺应用凭证时返回明确错误，不伪装成功")
    @GetMapping("/platforms/{platformCode}/auth-url")
    public R authUrl(@PathVariable String platformCode) {
        try {
            Integer userId = SecurityUtils.getUser().getId().intValue();
            return R.ok(channelPlatformFactory.get(platformCode).startAuthorize(platformCode, userId));
        } catch (IllegalArgumentException | IllegalStateException e) {
            return AppApiSupport.failOnBusiness(e);
        }
    }

}
