package com.yshan.push.service.app;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yshan.push.vo.ChannelBindingVO;
import com.yshan.push.vo.DraftVO;
import com.yshan.push.vo.MineProfileVO;
import com.yshan.push.vo.MineQuotaVO;
import com.yshan.push.vo.MineSubscriptionVO;
import com.yshan.push.vo.PublishJobVO;

import java.util.List;

public interface MineAppService {

    MineProfileVO profile();

    MineSubscriptionVO subscription();

    MineQuotaVO quota();

    IPage<DraftVO> selectedUncreated(Page page);

    IPage<PublishJobVO> myPublished(Page page);

    List<ChannelBindingVO> bindings();
}
