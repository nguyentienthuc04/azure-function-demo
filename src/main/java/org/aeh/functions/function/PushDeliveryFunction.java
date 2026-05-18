package org.aeh.functions.function;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.microsoft.azure.functions.ExecutionContext;
import com.microsoft.azure.functions.annotation.FunctionName;
import com.microsoft.azure.functions.annotation.ServiceBusTopicTrigger;
import lombok.extern.slf4j.Slf4j;
import org.aeh.functions.dto.PushNotificationMessage;
import org.aeh.functions.service.PushService;

import java.util.logging.Logger;

@Slf4j
public class PushDeliveryFunction {

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();
    private static final PushService PUSH_SERVICE = new PushService();

    @FunctionName("PushDeliveryFunction")
    public void run(
            @ServiceBusTopicTrigger(
                    name = "message",
                    topicName = "edu.notification.push",
                    subscriptionName = "edu.notification.push.subscription",
                    connection = "SERVICE_BUS_CONNECTION")
            String body,
            final ExecutionContext context) {

        log.info("Received push message: {}",body);

        PushNotificationMessage message;
        try {
            message = OBJECT_MAPPER.readValue(body, PushNotificationMessage.class);
        } catch (Exception e) {
            log.error("Failed to deserialize push message body: {}",e.getMessage());
            return;
        }

        boolean success = PUSH_SERVICE.sendToNotificationHubs(message);
        if (!success) {
            throw new RuntimeException("Push delivery failed");
        }
    }
}
