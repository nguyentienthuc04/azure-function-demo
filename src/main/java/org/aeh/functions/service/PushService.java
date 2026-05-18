package org.aeh.functions.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.aeh.functions.dto.PushNotificationMessage;

import java.util.logging.Logger;

@Slf4j
public class PushService {


    private final ObjectMapper objectMapper;
    private final String connectionString;
    private final String hubName;

    public PushService() {
        this.objectMapper = new ObjectMapper();
        this.connectionString = getEnv("AZURE_NOTIFICATION_HUB_CONNECTION_STRING", "");
        this.hubName = getEnv("AZURE_NOTIFICATION_HUB_NAME", "");
    }

    public boolean sendToNotificationHubs(PushNotificationMessage message) {
        return true;
    }

    private static String getEnv(String key, String defaultValue) {
        String value = System.getenv(key);
        return value == null ? defaultValue : value;
    }
}
