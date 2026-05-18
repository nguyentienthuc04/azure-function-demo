package org.aeh.functions.dto;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EmailNotificationMessage {
    private String to;
    private String subject;
    private String body;
    private String correlationId;
    private Long tenantId;
    private String priority;
}
