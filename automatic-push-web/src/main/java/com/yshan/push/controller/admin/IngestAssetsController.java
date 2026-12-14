package com.yshan.push.controller.admin;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yshan.common.core.util.R;
import com.yshan.common.log.annotation.SysLog;
import com.yshan.push.entity.IngestAssets;
import com.yshan.push.service.IngestAssetsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.http.HttpHeaders;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import lombok.extern.slf4j.Slf4j;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 待选素材池
 *
 * @author Liuzl
 * @date 2026-11-24 20:29:01
 */
@Slf4j
@RestController
@RequestMapping("/ingestassets" )
@Tag(description = "ingestassets" , name = "待选素材池管理" )
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
@SecurityRequirement(name = HttpHeaders.AUTHORIZATION)
public class IngestAssetsController {

    private final IngestAssetsService ingestAssetsService;

    /**
     * 分页查询
     * @param page 分页对象
     * @param ingestAssets 待选素材池
     * @return
     */
    @Operation(summary = "分页查询", description = "分页查询")
    @GetMapping("/page" )
    @PreAuthorize("@pms.hasPermission('push_ingestassets_view')" )
    public R getIngestAssetsPage(Page page, IngestAssets ingestAssets) {
        return R.ok(ingestAssetsService.page(page, Wrappers.query(ingestAssets)));
    }


    /**
     * 通过id查询待选素材池
     * @param id id
     * @return R
     */
    @Operation(summary = "通过id查询", description = "通过id查询")
    @GetMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('push_ingestassets_view')" )
    public R getById(@PathVariable("id" ) Integer id) {
        return R.ok(ingestAssetsService.getById(id));
    }

    /**
     * 新增待选素材池
     * @param ingestAssets 待选素材池
     * @return R
     */
    @Operation(summary = "新增待选素材池", description = "新增待选素材池")
    @SysLog("新增待选素材池" )
    @PostMapping
    @PreAuthorize("@pms.hasPermission('push_ingestassets_add')" )
    public R save(@RequestBody IngestAssets ingestAssets) {
        return R.ok(ingestAssetsService.save(ingestAssets));
    }

    /**
     * 修改待选素材池
     * @param ingestAssets 待选素材池
     * @return R
     */
    @Operation(summary = "修改待选素材池", description = "修改待选素材池")
    @SysLog("修改待选素材池" )
    @PutMapping
    @PreAuthorize("@pms.hasPermission('push_ingestassets_edit')" )
    public R updateById(@RequestBody IngestAssets ingestAssets) {
        return R.ok(ingestAssetsService.updateById(ingestAssets));
    }

    /**
     * 通过id删除待选素材池
     * @param id id
     * @return R
     */
    @Operation(summary = "通过id删除待选素材池", description = "通过id删除待选素材池")
    @SysLog("通过id删除待选素材池" )
    @DeleteMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('push_ingestassets_del')" )
    public R removeById(@PathVariable Integer id) {
        return R.ok(ingestAssetsService.removeById(id));
    }

}
