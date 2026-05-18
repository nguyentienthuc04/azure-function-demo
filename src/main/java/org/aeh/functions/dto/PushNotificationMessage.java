package org.aeh.functions.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PushNotificationMessage {
    private String body;
    private Map<String, Object> payload;
    private String tagExpression;
    private String title;
    /** "high" or "normal" — passed to Azure Notification Hubs for delivery priority */
    private String priority;
}
