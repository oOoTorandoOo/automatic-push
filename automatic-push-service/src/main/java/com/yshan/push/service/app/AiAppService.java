package com.yshan.push.service.app;

import com.yshan.push.dto.app.AiBindDTO;
import com.yshan.push.dto.app.AiConfigDTO;
import com.yshan.push.dto.app.DraftGenerateDTO;
import com.yshan.push.entity.UserDraft;
import com.yshan.push.vo.AiConfigVO;
import com.yshan.push.vo.AiGeneratedContent;
import com.yshan.push.vo.AiModelVO;

import java.util.List;

public interface AiAppService {

    List<AiModelVO> listModels();

    /**
     * 为指定提供商保存用户自己的 API Key，不影响其他已绑定的提供商。
     */
    AiModelVO bindUserKey(AiBindDTO dto);

    /**
     * 本次生成是否应扣平台 AI 额度。已绑定自有 Key 时返回 false。
     */
    boolean consumePlatformQuota(DraftGenerateDTO dto);

    AiConfigVO getConfig();

    AiConfigVO saveConfig(AiConfigDTO dto);

    AiGeneratedContent generateBody(UserDraft draft, DraftGenerateDTO dto);
}
