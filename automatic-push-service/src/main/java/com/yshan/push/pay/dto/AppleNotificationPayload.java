package com.yshan.push.pay.dto;

import com.yshan.trading.dto.pay.apple.NotificationData;
import lombok.Data;

@Data
public class AppleNotificationPayload {
    private String notificationType;  // DID_RENEW / EXPIRED 等
    private String subtype;
    private String version;
    private NotificationData data;
}

