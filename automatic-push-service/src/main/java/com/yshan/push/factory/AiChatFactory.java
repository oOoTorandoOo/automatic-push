package com.yshan.push.factory;

import com.yshan.push.ai.AiChatService;
import com.yshan.push.entity.AiModel;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * 按模型编码或厂商编码选择已对接的 AI 客户端。
 */
@Component
public class AiChatFactory {

    private final Map<String, AiChatService> clients;

    public AiChatFactory(List<AiChatService> services) {
        Map<String, AiChatService> map = new HashMap<String, AiChatService>();
        if (services != null) {
            for (AiChatService service : services) {
                put(map, service.providerCode(), service);
                String[] aliases = service.aliases();
                if (aliases == null) {
                    continue;
                }
                for (String alias : aliases) {
                    put(map, alias, service);
                }
            }
        }
        this.clients = map;
    }

    /**
     * 返回可调用的客户端。未对接时返回 null。
     */
    public AiChatService get(AiModel model) {
        if (model == null) {
            return null;
        }
        AiChatService client = lookup(model.getModelCode());
        if (client != null) {
            return client;
        }
        return lookup(model.getProvider());
    }

    public boolean supports(AiModel model) {
        return get(model) != null;
    }

    private AiChatService lookup(String code) {
        if (StringUtils.isBlank(code)) {
            return null;
        }
        return clients.get(code.trim().toLowerCase(Locale.ROOT));
    }

    private void put(Map<String, AiChatService> map, String code, AiChatService service) {
        if (StringUtils.isBlank(code) || service == null) {
            return;
        }
        map.put(code.trim().toLowerCase(Locale.ROOT), service);
    }
}
