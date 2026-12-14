package com.yshan.push.service.app;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yshan.push.dto.app.DraftConfirmDTO;
import com.yshan.push.dto.app.DraftManualDTO;
import com.yshan.push.dto.app.DraftGenerateDTO;
import com.yshan.push.dto.app.DraftSaveDTO;
import com.yshan.push.entity.UserDraft;
import com.yshan.push.vo.DraftVO;

public interface DraftAppService {

    IPage<DraftVO> pagePool(Page page, Integer status, Boolean uncreatedOnly);

    DraftVO detail(Integer id);

    DraftVO save(Integer id, DraftSaveDTO dto);

    DraftVO confirm(Integer id, DraftConfirmDTO dto);

    DraftVO createManual(DraftManualDTO dto);

    DraftVO generate(Integer id, DraftGenerateDTO dto);

    void cancel(Integer id);

    DraftVO toVo(UserDraft draft);

    UserDraft requireOwnedDraft(Integer id);
}
