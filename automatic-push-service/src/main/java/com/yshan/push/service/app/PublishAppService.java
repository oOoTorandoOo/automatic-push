package com.yshan.push.service.app;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yshan.push.dto.app.PublishSubmitDTO;
import com.yshan.push.dto.app.PublishUpdateDTO;
import com.yshan.push.vo.PublishJobVO;
import com.yshan.push.vo.PublishPreviewVO;

public interface PublishAppService {

    IPage<PublishJobVO> pageJobs(Page page, String tab);

    PublishJobVO detail(Integer jobId);

    PublishPreviewVO preview(Integer jobId);

    PublishJobVO submit(PublishSubmitDTO dto);

    PublishJobVO update(Integer jobId, PublishUpdateDTO dto);

    /** 保存任务内容后，按选中账号调用第三方平台发帖。 */
    PublishJobVO send(Integer jobId, PublishUpdateDTO dto);

    PublishJobVO retry(Integer jobId);

    void cancel(Integer jobId);

    void delete(Integer jobId);
}
