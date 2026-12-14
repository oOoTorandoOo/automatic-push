package com.yshan.push.job;

import cn.hutool.core.util.StrUtil;
import com.xxl.job.core.context.XxlJobHelper;
import com.xxl.job.core.handler.annotation.XxlJob;
import com.yshan.push.assets.fetch.rss.ContentFetchResult;
import com.yshan.push.assets.service.ContentAssetsService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.util.List;

/**
 * 定时拉取 RSS 内容源。调度中心 JobHandler 名称：rssContentFetchJob。
 * 任务参数留空时按各源的采集间隔拉取；参数填内容源 ID 时立刻拉取该源。
 */
@Slf4j
@Component
public class ContentFetchJob {

    public static final String HANDLER = "rssContentFetchJob";

    @Autowired
    private ContentAssetsService contentIngestService;

    @XxlJob("contentFetchJob")
    public void contentFetchJob() {
        String param = StrUtil.trim(XxlJobHelper.getJobParam());
        XxlJobHelper.log("开始拉取订阅内容源，param={}", param);
        try {
            ContentFetchResult result;
            if (StrUtil.isBlank(param)) {
                result = contentIngestService.fetchDueSources();
            } else {
                List<String> sourceIds = StrUtil.splitTrim(param, ",");
                if(!CollectionUtils.isEmpty(sourceIds)) {
                    for (String sourceId : sourceIds) {
                        result = contentIngestService.fetchSource(Integer.valueOf(sourceId));
                        log.info("内容源【{}】拉取完成，新增素材{}条，成功{}个，失败{}个",
                                sourceId, result.getInserted(), result.getSuccessSources(), result.getFailedSources());
                    }
                }
            }
            log.info("订阅内容源{}拉取完成", param);

        } catch (Exception ex) {
            log.info("拉取订阅内容源异常：{}", ex.getMessage());
            XxlJobHelper.log(ex);
            XxlJobHelper.handleFail(ex.getMessage());
        }
    }
}
