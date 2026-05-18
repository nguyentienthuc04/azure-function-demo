package org.aeh.functions.function;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.microsoft.azure.functions.annotation.*;
import com.microsoft.azure.functions.*;
import lombok.extern.slf4j.Slf4j;
import org.aeh.functions.dto.EmailNotificationMessage;
import org.aeh.functions.service.EmailService;

/**
 * Azure Functions with Service Topic Trigger.
 */
@Slf4j
public class EmailDeliveryFunction {
    /**
     * This function will be invoked when a new message is received at the Service Bus Topic.
     */
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();
    private static final EmailService EMAIL_SERVICE = new EmailService();
    @FunctionName("EmailDeliveryFunction")
    public void run(
        @ServiceBusTopicTrigger(
            name = "message",
            topicName = "edu.notification.email",
            subscriptionName = "edu.notification.email.subscription",
            connection = "SERVICE_BUS_CONNECTION"
        )
        String body,
        final ExecutionContext context
    ) {
        log.error("Received email message: {}",body);

        EmailNotificationMessage message;
        try {
            message = OBJECT_MAPPER.readValue(body, EmailNotificationMessage.class);
        } catch (Exception e) {
            log.error("Failed to deserialize message body: {}",e.getMessage());
            return;
        }

        boolean success = EMAIL_SERVICE.sendViaAzureCommunicationService(message);
        if (!success) {
            success = EMAIL_SERVICE.sendViaSendGrid(message);
        }

        if (!success) {
            throw new RuntimeException("All email providers failed");
        }
    }
}