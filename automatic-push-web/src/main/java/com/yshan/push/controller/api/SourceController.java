package com.yshan.push.controller.api;

import com.yshan.common.core.util.R;
import com.yshan.common.security.annotation.Inner;
import com.yshan.common.security.service.HxjUser;
import com.yshan.common.security.util.SecurityUtils;
import com.yshan.push.assets.entity.ContentSource;
import com.yshan.push.assets.entity.UserContentSource;
import com.yshan.push.assets.service.ContentSourceService;
import com.yshan.push.assets.service.UserContentSourceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.http.HttpHeaders;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 选品：待选池列表、详情、选入作品池、按租户丢弃。
 */
@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/source")
@Tag(description = "source", name = "选品待选池")
@SecurityRequirement(name = HttpHeaders.AUTHORIZATION)
public class SourceController {

    private final ContentSourceService contentSourceService;
    private final UserContentSourceService userContentSourceService;

    @Inner(value = false)
    @Operation(summary = "可选内容源（用于列表过滤）")
    @GetMapping("/list")
    public R sources(@RequestParam(value = "sourceIds", required = false) String sourceIds) {

        try {
            if(StringUtils.isBlank(sourceIds)) {
                return R.ok(contentSourceService.listSources());
            }

            List<Integer> ids = new ArrayList<>();
            for (String id : sourceIds.split(",")) {
                if (StringUtils.isNotBlank(id)) {
                    ids.add(Integer.valueOf(id.trim()));
                }
            }
            return R.ok(contentSourceService.getSources(ids));

        } catch (IllegalArgumentException | IllegalStateException e) {
            return R.failed(e.getMessage());
        }
    }

    @Operation(summary = "内容源详情")
    @GetMapping("/{sourceId}")
    public R detail(@PathVariable Integer sourceId) {
        try {
            ContentSource source = contentSourceService.getById(sourceId);
            return R.ok(source);
        } catch (IllegalArgumentException | IllegalStateException e) {
            return R.failed(e.getMessage());
        }
    }

    @Operation(summary = "新增内容源")
    @PostMapping("/create")
    public R create(@RequestBody ContentSource body) {
        try {
            HxjUser user = requireUser();
            if (body == null || StringUtils.isBlank(body.getSourceName())) {
                return R.failed("名称不能为空");
            }
            if (StringUtils.isBlank(body.getSourceUrl())) {
                return R.failed("地址不能为空");
            }
            LocalDateTime now = LocalDateTime.now();
            ContentSource source = new ContentSource();
            source.setSourceName(body.getSourceName().trim());
            source.setSourceUrl(body.getSourceUrl().trim());
            source.setSourceType(normalizeType(body.getSourceType()));
            source.setDescription(StringUtils.trimToNull(body.getDescription()));
            source.setFetchIntervalMin(body.getFetchIntervalMin() == null || body.getFetchIntervalMin() < 1 ? 60 : body.getFetchIntervalMin());
            source.setStatus(1);
            source.setIsSystem(0);
            source.setIsOpen(0);
            source.setIsProxy(body.getIsProxy() == null ? 0 : body.getIsProxy());
            source.setDeleteMark(0);
            source.setLastFetchStatus(0);
            source.setTenantId(user.getTenantId().intValue());
            source.setCreatedBy(user.getId().intValue());
            source.setCreatedTime(now);
            source.setUpdatedTime(now);
            contentSourceService.save(source);

            UserContentSource link = new UserContentSource();
            link.setTenantId(user.getTenantId().intValue());
            link.setSourceId(source.getId());
            link.setSourceName(source.getSourceName());
            link.setSourceUrl(source.getSourceUrl());
            link.setStatus(0);
            link.setDeleteMark(0);
            link.setCreatedBy(user.getId().intValue());
            link.setCreatedTime(now);
            link.setUpdatedTime(now);
            userContentSourceService.save(link);
            return R.ok(source.getId());
        } catch (IllegalArgumentException | IllegalStateException e) {
            return R.failed(e.getMessage());
        }
    }

    @Operation(summary = "内容源逻辑删除")
    @PostMapping("/delete/{sourceId}")
    public R delete(@PathVariable Integer sourceId) {
        try {
            HxjUser user = requireUser();
            ContentSource source = ownedSource(user, sourceId);
            LocalDateTime now = LocalDateTime.now();
            source.setDeleteMark(1);
            source.setUpdatedTime(now);
            contentSourceService.updateById(source);
            UserContentSource link = userContentSourceService.getByTenantIdAndSid(user.getTenantId().intValue(), sourceId);
            if (link != null) {
                link.setDeleteMark(1);
                link.setUpdatedTime(now);
                userContentSourceService.updateById(link);
            }
            return R.ok(true);
        } catch (IllegalArgumentException | IllegalStateException e) {
            return R.failed(e.getMessage());
        }
    }

    @Operation(summary = "内容源更新")
    @PostMapping("/update")
    public R updateById(@RequestBody ContentSource contentSource) {
        try {
            if (contentSource == null || contentSource.getId() == null) {
                return R.failed("内容源ID不能为空");
            }
            HxjUser user = requireUser();
            ContentSource source = ownedSource(user, contentSource.getId());
            if (StringUtils.isBlank(contentSource.getSourceName())) {
                return R.failed("名称不能为空");
            }
            if (StringUtils.isBlank(contentSource.getSourceUrl())) {
                return R.failed("地址不能为空");
            }
            source.setSourceName(contentSource.getSourceName().trim());
            source.setSourceUrl(contentSource.getSourceUrl().trim());
            source.setSourceType(normalizeType(contentSource.getSourceType()));
            source.setDescription(StringUtils.trimToNull(contentSource.getDescription()));
            if (contentSource.getFetchIntervalMin() != null && contentSource.getFetchIntervalMin() > 0) {
                source.setFetchIntervalMin(contentSource.getFetchIntervalMin());
            }
            source.setUpdatedTime(LocalDateTime.now());
            contentSourceService.updateById(source);
            UserContentSource link = userContentSourceService.getByTenantIdAndSid(user.getTenantId().intValue(), source.getId());
            if (link != null) {
                link.setSourceName(source.getSourceName());
                link.setSourceUrl(source.getSourceUrl());
                link.setUpdatedTime(LocalDateTime.now());
                userContentSourceService.updateById(link);
            }
            return R.ok(true);
        } catch (IllegalArgumentException | IllegalStateException e) {
            return R.failed(e.getMessage());
        }
    }

    private HxjUser requireUser() {
        HxjUser user = SecurityUtils.getUser();
        if (user == null || user.getTenantId() == null || user.getId() == null) {
            throw new IllegalStateException("未登录");
        }
        return user;
    }

    private ContentSource ownedSource(HxjUser user, Integer sourceId) {
        ContentSource source = contentSourceService.getById(sourceId);
        if (source == null || Integer.valueOf(1).equals(source.getDeleteMark())) {
            throw new IllegalArgumentException("内容源不存在");
        }
        if (Integer.valueOf(1).equals(source.getIsSystem()) || Integer.valueOf(0).equals(source.getTenantId())) {
            throw new IllegalStateException("系统源不能修改");
        }
        if (user.getTenantId().intValue() != source.getTenantId()) {
            throw new IllegalStateException("内容源不属于该用户");
        }
        return source;
    }

    private int normalizeType(Integer sourceType) {
        if (sourceType == null || sourceType < 1 || sourceType > 3) {
            return 1;
        }
        return sourceType;
    }

}