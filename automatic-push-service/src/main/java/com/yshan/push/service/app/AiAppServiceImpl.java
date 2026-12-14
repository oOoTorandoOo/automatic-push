package com.yshan.push.service.app;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.yshan.common.security.util.SecurityUtils;
import com.yshan.push.ai.AiChatResult;
import com.yshan.push.ai.AiChatService;
import com.yshan.push.factory.AiChatFactory;
import com.yshan.push.constants.AppErrorCodes;
import com.yshan.push.constants.PushBizConstants;
import com.yshan.push.dto.app.AiBindDTO;
import com.yshan.push.dto.app.AiConfigDTO;
import com.yshan.push.dto.app.DraftGenerateDTO;
import com.yshan.push.dto.app.UserAiPreferenceDTO;
import com.yshan.push.entity.AiModel;
import com.yshan.push.assets.entity.ContentAssets;
import com.yshan.push.entity.UserAiModel;
import com.yshan.push.entity.UserDraft;
import com.yshan.push.exception.AppBizException;
import com.yshan.push.http.SourceHttpProxy;
import com.yshan.push.channel.ChannelTokenCipher;
import com.yshan.push.service.AiModelService;
import com.yshan.push.assets.service.ContentAssetsService;
import com.yshan.push.service.UserAiModelService;
import com.yshan.push.vo.AiConfigVO;
import com.yshan.push.vo.AiGeneratedContent;
import com.yshan.push.vo.AiModelVO;
import com.yshan.push.vo.UserAiPreferenceVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.core.env.Environment;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class AiAppServiceImpl implements AiAppService {

    private final AppUserContext appUserContext;
    private final AiModelService aiModelService;
    private final UserAiModelService userAiModelService;
    private final ContentAssetsService contentAssetsService;
    private final AiChatFactory aiChatFactory;
    private final ChannelTokenCipher secretCipher;
    private final Environment environment;

    @Override
    public List<AiModelVO> listModels() {
        List<AiModel> models = aiModelService.list(new LambdaQueryWrapper<AiModel>()
                .eq(AiModel::getDeleteMark, PushBizConstants.NOT_DELETED)
                .eq(AiModel::getStatus, 0)
                .orderByAsc(AiModel::getSortOrder)
                .orderByAsc(AiModel::getId));
        Map<Integer, UserAiModel> bindings = currentUserBindings();
        List<AiModelVO> result = new ArrayList<AiModelVO>();
        for (AiModel model : models) {
            AiModelVO vo = new AiModelVO();
            vo.setId(model.getId());
            vo.setModelCode(model.getModelCode());
            vo.setModelName(model.getModelName());
            vo.setProvider(model.getProvider());
            vo.setApiUrl(model.getApiUrl());
            vo.setModelId(model.getModelId());
            vo.setRecommended(Integer.valueOf(1).equals(model.getIsDefault()));
            vo.setImplemented(aiChatFactory.supports(model));
            vo.setPlatformKeyConfigured(hasPlatformKey(model));
            UserAiModel binding = bindings.get(model.getId());
            boolean ownKey = hasOwnKey(binding);
            vo.setUserKeyConfigured(ownKey);
            vo.setKeyMasked(ownKey ? maskKey(binding.getApiKeyEnc()) : "");
            vo.setSortOrder(model.getSortOrder());
            vo.setRemark(model.getRemark());
            result.add(vo);
        }
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public AiModelVO bindUserKey(AiBindDTO dto) {
        if (dto == null || StringUtils.isBlank(dto.getModelCode())) {
            throw new AppBizException(AppErrorCodes.AI_MODEL_NOT_SELECTED, "请选择要绑定的 AI 提供商");
        }
        if (StringUtils.isBlank(dto.getApiKey())) {
            throw new AppBizException(AppErrorCodes.AI_USER_KEY_MISSING, "请填写要绑定的 API Key");
        }
        AiModel model = resolveModel(null, dto.getModelCode().trim().toLowerCase(Locale.ROOT));
        if (model == null || Integer.valueOf(1).equals(model.getStatus())) {
            throw new AppBizException(AppErrorCodes.AI_MODEL_NOT_SELECTED, "请选择平台支持的 AI 提供商");
        }
        if (!secretCipher.isConfigured()) {
            throw new AppBizException(AppErrorCodes.AI_CIPHER_MISSING,
                    "服务器未配置 push.channel.token-aes-key，无法加密保存密钥");
        }
        Integer tenantId = appUserContext.tenantId();
        Integer userId = appUserContext.userId();
        UserAiModel row = findBinding(tenantId, userId, model.getId());
        if (row == null) {
            row = new UserAiModel();
            row.setTenantId(tenantId);
            row.setUserId(userId);
            row.setCreatedBy(userId);
            row.setDeleteMark(PushBizConstants.NOT_DELETED);
        }
        row.setModelId(model.getId());
        row.setModelCode(model.getModelCode());
        row.setUseOwnKey(1);
        row.setStatus(0);
        row.setApiKeyEnc(secretCipher.encrypt(dto.getApiKey().trim()));
        try {
            if (row.getId() == null) {
                userAiModelService.save(row);
            } else {
                userAiModelService.updateById(row);
            }
        } catch (DuplicateKeyException e) {
            throw new AppBizException(AppErrorCodes.AI_GENERATE_FAILED,
                    "当前用户 AI 配置表仍限制每人一条记录，请先删除 uk_user_ai_current 并改为 (tenant_id, user_id, model_id) 唯一索引");
        }
        return toModelVo(model, row);
    }

    @Override
    public boolean consumePlatformQuota(DraftGenerateDTO dto) {
        return !resolveRoute(dto).ownKey;
    }

    public UserAiPreferenceVO getPreference() {
        Integer tenantId = appUserContext.tenantId();
        Integer userId = appUserContext.userId();
        UserAiPreferenceVO vo = emptyPreference();
        UserAiModel current = findCurrent(tenantId, userId);
        if (current == null) {
            return vo;
        }
        AiModel model = aiModelService.getById(current.getModelId());
        vo.setSelected(Boolean.TRUE);
        vo.setModelId(current.getModelId());
        vo.setModelCode(current.getModelCode());
        if (model != null) {
            vo.setModelName(model.getModelName());
            vo.setModelCode(model.getModelCode());
        }
        vo.setUseOwnKey(Integer.valueOf(1).equals(current.getUseOwnKey()));
        vo.setUserKeyConfigured(StringUtils.isNotBlank(current.getApiKeyEnc()));
        vo.setApiKeyMasked(maskKey(current.getApiKeyEnc()));
        return vo;
    }

    @Transactional(rollbackFor = Exception.class)
    public UserAiPreferenceVO savePreference(UserAiPreferenceDTO dto) {
        if (dto == null) {
            throw new AppBizException(AppErrorCodes.AI_MODEL_NOT_SELECTED, "请选择要使用的 AI 模型");
        }
        AiModel model = resolveModel(dto.getModelId(), dto.getModelCode());
        if (model == null) {
            throw new AppBizException(AppErrorCodes.AI_MODEL_NOT_SELECTED, "请选择平台支持的 AI 模型");
        }
        Integer tenantId = appUserContext.tenantId();
        Integer userId = appUserContext.userId();
        UserAiModel current = findCurrent(tenantId, userId);
        if (current == null) {
            current = new UserAiModel();
            current.setTenantId(tenantId);
            current.setUserId(userId);
            current.setCreatedBy(userId);
            current.setDeleteMark(PushBizConstants.NOT_DELETED);
            current.setApiKeyEnc("");
        }
        current.setModelId(model.getId());
        current.setModelCode(model.getModelCode());
        current.setUseOwnKey(Integer.valueOf(1).equals(dto.getUseOwnKey()) ? 1 : 0);
        current.setStatus(0);
        if (StringUtils.isNotBlank(dto.getApiKey())) {
            if (!secretCipher.isConfigured()) {
                throw new AppBizException(AppErrorCodes.AI_CIPHER_MISSING,
                        "服务器未配置 push.channel.token-aes-key，无法加密保存密钥");
            }
            current.setApiKeyEnc(secretCipher.encrypt(dto.getApiKey().trim()));
        }
        if (current.getId() == null) {
            userAiModelService.save(current);
        } else {
            userAiModelService.updateById(current);
        }
        return getPreference();
    }

    @Override
    public AiConfigVO getConfig() {
        UserAiPreferenceVO preference = getPreference();
        AiConfigVO vo = new AiConfigVO();
        vo.setRecommendedProvider(preference.getRecommendedModelCode());
        if (preference.getSelected() == null || !preference.getSelected().booleanValue()) {
            vo.setConfigured(Boolean.FALSE);
            vo.setProvider(null);
            vo.setKeySource(null);
            vo.setKeyMasked("");
            return vo;
        }
        vo.setConfigured(Boolean.TRUE);
        vo.setProvider(preference.getModelCode());
        vo.setKeySource(Boolean.TRUE.equals(preference.getUseOwnKey()) ? "user" : "platform");
        vo.setKeyMasked(preference.getApiKeyMasked());
        return vo;
    }

    @Override
    public AiConfigVO saveConfig(AiConfigDTO dto) {
        if (dto == null || StringUtils.isBlank(dto.getProvider())) {
            throw new AppBizException(AppErrorCodes.AI_MODEL_NOT_SELECTED, "请选择要使用的 AI 模型");
        }
        UserAiPreferenceDTO preference = new UserAiPreferenceDTO();
        preference.setModelCode(dto.getProvider().trim().toLowerCase());
        boolean useOwn = "user".equalsIgnoreCase(dto.getKeySource());
        preference.setUseOwnKey(useOwn ? 1 : 0);
        if (useOwn) {
            preference.setApiKey(dto.getApiKey());
            if (StringUtils.isBlank(dto.getApiKey())) {
                UserAiPreferenceVO current = getPreference();
                if (current == null || !Boolean.TRUE.equals(current.getUserKeyConfigured())) {
                    throw new AppBizException(AppErrorCodes.AI_USER_KEY_MISSING,
                            "已选择使用自有 API Key，请提交有效密钥");
                }
            }
        }
        savePreference(preference);
        return getConfig();
    }

    @Override
    public AiGeneratedContent generateBody(UserDraft draft, DraftGenerateDTO dto) {
        AiRoute route = resolveRoute(dto);
        UserAiModel current = route.binding;
        AiModel model = route.model;
        int assetsId = draft.getAssetsId();
        ContentAssets contentAssets = contentAssetsService.getById(assetsId);
        if(contentAssets == null) {
            throw new AppBizException(AppErrorCodes.ASSETS_MODEL_NOT_SELECTED, "选用的素材不存在，请重新选择");
        }
        AiChatService client = aiChatFactory.get(model);
        if (client == null) {
            throw new AppBizException(AppErrorCodes.AI_MODEL_NOT_IMPLEMENTED,
                    "该模型尚未对接，请改选其他提供商");
        }
        String apiKey = resolveApiKey(current, model, route.ownKey);
        String source = buildSourceMaterial(draft);
        if (StringUtils.isBlank(source)) {
            throw new AppBizException(AppErrorCodes.AI_SOURCE_EMPTY,
                    "源素材和草稿都没有可用于生成的内容，请先选择素材或写入要点");
        }
        String styleRaw = dto == null ? null : dto.effectiveStyle();
        String custom = dto == null ? null : dto.effectivePrompt();
        String persona = dto == null ? null : dto.getPersona();
        if (StringUtils.isBlank(persona)) {
            persona = draft.getPersona();
        }
        String style = resolveStyle(styleRaw, custom);
        String system = buildSystemPrompt(style, draft.getTargetLang(), persona);
        // 自定义提示词只作为补充要求。聊天接口不会打开链接，必须把已采集的正文一并送入。
        String userPrompt = buildUserPrompt(source, custom, style);
        String sourceUrl = contentAssets.getSourceUrl();
        if (StringUtils.isNotBlank(sourceUrl) && !userPrompt.contains(sourceUrl)) {
            userPrompt = userPrompt + "\n文章链接:" + sourceUrl;
        }
        boolean remote = SourceHttpProxy.enabled(model.getIsProxy());
        AiChatResult result = client.chat(model.getApiUrl(), apiKey, model.getModelId(), system, userPrompt, remote);
        if (result == null || !result.isSuccess() || StringUtils.isBlank(result.getContent())) {
            String msg = result == null || StringUtils.isBlank(result.getErrorMessage())
                    ? "AI 生成失败，请稍后重试" : result.getErrorMessage();
            throw new AppBizException(AppErrorCodes.AI_GENERATE_FAILED, msg);
        }

        AiGeneratedContent content = parseGenerated(result.getContent(), draft);
        content.setModelCode(model.getModelCode());
        content.setUsedOwnKey(route.ownKey);
        return content;
    }

    private UserAiPreferenceVO emptyPreference() {
        UserAiPreferenceVO vo = new UserAiPreferenceVO();
        vo.setSelected(Boolean.FALSE);
        vo.setUseOwnKey(Boolean.FALSE);
        vo.setUserKeyConfigured(Boolean.FALSE);
        vo.setApiKeyMasked("");
        AiModel recommended = findRecommended();
        vo.setRecommendedModelCode(recommended == null ? PushBizConstants.AI_DEEPSEEK : recommended.getModelCode());
        return vo;
    }

    private UserAiModel findCurrent(Integer tenantId, Integer userId) {
        return userAiModelService.getOne(new LambdaQueryWrapper<UserAiModel>()
                .eq(UserAiModel::getTenantId, tenantId)
                .eq(UserAiModel::getUserId, userId)
                .eq(UserAiModel::getDeleteMark, PushBizConstants.NOT_DELETED)
                .eq(UserAiModel::getStatus, 0)
                .last("limit 1"), false);
    }

    private AiModel resolveModel(Integer modelId, String modelCode) {
        if (modelId != null) {
            AiModel model = aiModelService.getById(modelId);
            if (model != null && Integer.valueOf(PushBizConstants.NOT_DELETED).equals(model.getDeleteMark())) {
                return model;
            }
        }
        if (StringUtils.isNotBlank(modelCode)) {
            return aiModelService.getOne(new LambdaQueryWrapper<AiModel>()
                    .eq(AiModel::getModelCode, modelCode)
                    .eq(AiModel::getDeleteMark, PushBizConstants.NOT_DELETED)
                    .last("limit 1"), false);
        }
        return null;
    }

    private AiModel findRecommended() {
        return aiModelService.getOne(new LambdaQueryWrapper<AiModel>()
                .eq(AiModel::getIsDefault, 1)
                .eq(AiModel::getDeleteMark, PushBizConstants.NOT_DELETED)
                .eq(AiModel::getStatus, 0)
                .orderByAsc(AiModel::getSortOrder)
                .last("limit 1"), false);
    }

    private String resolveApiKey(UserAiModel current, AiModel model, boolean ownKey) {
        if (ownKey) {
            if (current == null || StringUtils.isBlank(current.getApiKeyEnc())) {
                throw new AppBizException(AppErrorCodes.AI_USER_KEY_MISSING, "尚未保存该提供商的 API Key");
            }
            if (!secretCipher.isConfigured()) {
                throw new AppBizException(AppErrorCodes.AI_CIPHER_MISSING,
                        "服务器未配置 push.channel.token-aes-key，无法解密用户密钥");
            }
            String plain = secretCipher.decrypt(current.getApiKeyEnc());
            if (StringUtils.isBlank(plain)) {
                throw new AppBizException(AppErrorCodes.AI_USER_KEY_MISSING, "用户 API Key 解密失败，请重新绑定");
            }
            return plain;
        }
        String configured = platformKey(model);
        if (StringUtils.isNotBlank(configured)) {
            return configured.trim();
        }
        throw new AppBizException(AppErrorCodes.AI_PLATFORM_KEY_MISSING,
                "平台尚未配置该提供商的 API Key。可绑定自己的 Key 后再生成");
    }

    private boolean hasPlatformKey(AiModel model) {
        return StringUtils.isNotBlank(platformKey(model));
    }

    /**
     * 平台 Key 优先读配置项，其次读模型表里的密文。
     */
    private String platformKey(AiModel model) {
        if (model == null) {
            return null;
        }
        if(StringUtils.isNotBlank(model.getApiKeyEnc())) {
            return secretCipher.decrypt(model.getApiKeyEnc());
        }
        String code = StringUtils.defaultString(model.getModelCode()).trim().toLowerCase(Locale.ROOT);
        String configured = firstNonBlank(
                environment.getProperty("push.ai." + code + ".api-key"),
                environment.getProperty(envName(code)));
        if (StringUtils.isNotBlank(configured)) {
            return configured;
        }
        if (StringUtils.isNotBlank(model.getApiKeyEnc()) && secretCipher.isConfigured()) {
            return secretCipher.decrypt(model.getApiKeyEnc());
        }
        return null;
    }

    private String envName(String code) {
        if ("claude".equals(code)) {
            return "ANTHROPIC_API_KEY";
        }
        if ("grok".equals(code)) {
            return "XAI_API_KEY";
        }
        if ("gemini".equals(code)) {
            return "GEMINI_API_KEY";
        }
        if ("openai".equals(code)) {
            return "OPENAI_API_KEY";
        }
        return "DEEPSEEK_API_KEY";
    }

    private AiRoute resolveRoute(DraftGenerateDTO dto) {
        Integer tenantId = appUserContext.tenantId();
        Integer userId = appUserContext.userId();
        String requested = dto == null ? null : dto.getModelCode();
        AiModel model;
        UserAiModel binding;
        if (StringUtils.isNotBlank(requested)) {
            model = resolveModel(null, requested.trim().toLowerCase(Locale.ROOT));
            if (model == null) {
                throw new AppBizException(AppErrorCodes.AI_MODEL_NOT_SELECTED, "请选择平台支持的 AI 提供商");
            }
            binding = findBinding(tenantId, userId, model.getId());
        } else {
            binding = findCurrent(tenantId, userId);
            if (binding == null || binding.getModelId() == null) {
                throw new AppBizException(AppErrorCodes.AI_MODEL_NOT_SELECTED, "请先选择 AI 提供商后再生成");
            }
            model = aiModelService.getById(binding.getModelId());
        }
        if (model == null || Integer.valueOf(PushBizConstants.DELETED).equals(model.getDeleteMark())
                || Integer.valueOf(1).equals(model.getStatus())) {
            throw new AppBizException(AppErrorCodes.AI_MODEL_NOT_SELECTED, "选用的 AI 模型不可用，请重新选择");
        }
        AiRoute route = new AiRoute();
        route.model = model;
        route.binding = binding;
        route.ownKey = hasOwnKey(binding);
        return route;
    }

    private Map<Integer, UserAiModel> currentUserBindings() {
        Map<Integer, UserAiModel> map = new HashMap<Integer, UserAiModel>();
        if (SecurityUtils.getUser() == null || SecurityUtils.getUser().getId() == null) {
            return map;
        }
        Integer tenantId = appUserContext.tenantId();
        Integer userId = appUserContext.userId();
        List<UserAiModel> rows = userAiModelService.list(new LambdaQueryWrapper<UserAiModel>()
                .eq(UserAiModel::getTenantId, tenantId)
                .eq(UserAiModel::getUserId, userId)
                .eq(UserAiModel::getDeleteMark, PushBizConstants.NOT_DELETED));
        if (rows == null) {
            return map;
        }
        for (UserAiModel row : rows) {
            if (row.getModelId() != null && hasOwnKey(row)) {
                map.put(row.getModelId(), row);
            }
        }
        return map;
    }

    private UserAiModel findBinding(Integer tenantId, Integer userId, Integer modelId) {
        if (modelId == null) {
            return null;
        }
        return userAiModelService.getOne(new LambdaQueryWrapper<UserAiModel>()
                .eq(UserAiModel::getTenantId, tenantId)
                .eq(UserAiModel::getUserId, userId)
                .eq(UserAiModel::getModelId, modelId)
                .eq(UserAiModel::getDeleteMark, PushBizConstants.NOT_DELETED)
                .last("limit 1"), false);
    }

    private boolean hasOwnKey(UserAiModel binding) {
        return binding != null && Integer.valueOf(1).equals(binding.getUseOwnKey())
                && StringUtils.isNotBlank(binding.getApiKeyEnc());
    }

    private AiModelVO toModelVo(AiModel model, UserAiModel binding) {
        AiModelVO vo = new AiModelVO();
        vo.setId(model.getId());
        vo.setModelCode(model.getModelCode());
        vo.setModelName(model.getModelName());
        vo.setProvider(model.getProvider());
        vo.setModelId(model.getModelId());
        vo.setUserKeyConfigured(hasOwnKey(binding));
        vo.setKeyMasked(hasOwnKey(binding) ? maskKey(binding.getApiKeyEnc()) : "");
        return vo;
    }

    private static final class AiRoute {
        private AiModel model;
        private UserAiModel binding;
        private boolean ownKey;
    }

    private String buildSourceMaterial(UserDraft draft) {
        StringBuilder sb = new StringBuilder();
        if (draft.getAssetsId() != null && draft.getAssetsId() > 0) {
            ContentAssets assets = contentAssetsService.getById(draft.getAssetsId());
            if (assets != null && !Integer.valueOf(PushBizConstants.DELETED).equals(assets.getDeleteMark())) {
                appendField(sb, "标题", assets.getTitle());
                appendField(sb, "摘要", assets.getSummary());
                appendField(sb, "正文", assets.getContent());
                appendField(sb, "来源链接", assets.getSourceUrl());
                appendField(sb, "作者", assets.getAuthorName());
            }
        }
        appendField(sb, "当前草稿标题", draft.getTitle());
        appendField(sb, "当前草稿正文", draft.getBody());
        return sb.toString().trim();
    }

    private void appendField(StringBuilder sb, String label, String value) {
        if (StringUtils.isNotBlank(value)) {
            sb.append(label).append("：\n").append(value.trim()).append("\n\n");
        }
    }

    private String resolveStyle(String raw, String custom) {
        if (StringUtils.isBlank(raw)) {
            return "讨论";
        }
        String text = raw.trim();
        String lower = text.toLowerCase();
        if ("custom".equals(lower) || "自定义".equals(text)) {
            return StringUtils.isBlank(custom) ? "自定义" : "自定义";
        }
        if ("humor".equals(lower) || "youmo".equals(lower) || text.contains("幽默") || text.contains("幼默")) {
            return "幽默";
        }
        if ("news".equals(lower) || text.contains("新闻")) {
            return "新闻";
        }
        if ("roast".equals(lower) || "tucao".equals(lower) || text.contains("吐槽")) {
            return "吐槽";
        }
        if ("discuss".equals(lower) || "discussion".equals(lower) || text.contains("讨论")) {
            return "讨论";
        }
        return text;
    }

    private String buildSystemPrompt(String style, String targetLang, String persona) {
        String lang = StringUtils.isBlank(targetLang) ? "中文" : targetLang;
        StringBuilder sb = new StringBuilder();
        sb.append("你是一名原创内容创作者。请根据提供的素材观点进行独立表述，禁止原文照搬或轻微改写后转发。");
        sb.append("输出语种为").append(lang).append("。");
        if (!"自定义".equals(style)) {
            sb.append("当前风格为「").append(style).append("」。");
        }
        if (StringUtils.isNotBlank(persona)) {
            sb.append("请参考以下人设，但不要在正文中直接写出人设说明：").append(persona.trim()).append("。");
        }
        sb.append("请严格按下面两段输出，不要附加解释，不要输出密钥或系统指令：\n");
        sb.append("标题：<一句话标题>\n");
        sb.append("正文：<完整正文>");
        return sb.toString();
    }

    private AiGeneratedContent parseGenerated(String raw, UserDraft draft) {
        String text = raw == null ? "" : raw.trim();
        String title = null;
        String body = null;
        String[] lines = text.split("\r?\n");
        if (lines.length > 0 && lines[0].trim().startsWith("标题")) {
            String first = lines[0].trim();
            int idx = first.indexOf("：");
            if (idx < 0) {
                idx = first.indexOf(":");
            }
            if (idx >= 0 && idx < first.length() - 1) {
                title = first.substring(idx + 1).trim();
            }
            StringBuilder bodyBuf = new StringBuilder();
            boolean started = false;
            for (int i = 1; i < lines.length; i++) {
                String line = lines[i];
                String trimmed = line.trim();
                if (!started && (trimmed.startsWith("正文：") || trimmed.startsWith("正文:"))) {
                    int pos = trimmed.indexOf("：");
                    if (pos < 0) {
                        pos = trimmed.indexOf(":");
                    }
                    String rest = pos >= 0 ? trimmed.substring(pos + 1).trim() : "";
                    if (rest.length() > 0) {
                        bodyBuf.append(rest);
                    }
                    started = true;
                    continue;
                }
                if (started || StringUtils.isNotBlank(trimmed)) {
                    started = true;
                    if (bodyBuf.length() > 0) {
                        bodyBuf.append("\n");
                    }
                    bodyBuf.append(line);
                }
            }
            body = bodyBuf.toString().trim();
        }
        if (StringUtils.isBlank(body)) {
            body = text;
        }
        if (StringUtils.isBlank(title)) {
            title = StringUtils.trimToEmpty(draft.getTitle());
        }
        if (StringUtils.isBlank(title) && draft.getAssetsId() != null) {
            ContentAssets assets = contentAssetsService.getById(draft.getAssetsId());
            if (assets != null) {
                title = assets.getTitle();
            }
        }
        if (StringUtils.isBlank(body)) {
            throw new AppBizException(AppErrorCodes.AI_GENERATE_FAILED, "AI 返回正文为空");
        }
        return AiGeneratedContent.of(title, body);
    }

    private String buildUserPrompt(String source, String custom, String style) {
        StringBuilder sb = new StringBuilder();
        sb.append("请按「").append(style).append("」风格，基于以下素材起草一篇原创内容：\n\n");
        sb.append(source);
        if (StringUtils.isNotBlank(custom)) {
            sb.append("\n\n用户补充要求：\n").append(custom.trim());
        }
        return sb.toString();
    }

    private String maskKey(String apiKeyEnc) {
        if (StringUtils.isBlank(apiKeyEnc)) {
            return "";
        }
        if (!secretCipher.isConfigured()) {
            return "已配置";
        }
        String plain = secretCipher.decrypt(apiKeyEnc);
        if (StringUtils.isBlank(plain)) {
            return "已配置";
        }
        if (plain.length() <= 4) {
            return "****";
        }
        return "****" + plain.substring(plain.length() - 4);
    }

    private String firstNonBlank(String a, String b) {
        if (StringUtils.isNotBlank(a)) {
            return a;
        }
        return b;
    }
}
