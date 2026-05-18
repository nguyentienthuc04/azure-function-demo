package org.aeh.functions.service;

import com.azure.communication.email.EmailClient;
import com.azure.communication.email.EmailClientBuilder;
import lombok.extern.slf4j.Slf4j;
import org.aeh.functions.dto.EmailNotificationMessage;
import com.azure.communication.email.models.EmailMessage;
import com.sendgrid.Method;
import com.sendgrid.Request;
import com.sendgrid.Response;
import com.sendgrid.SendGrid;
import com.sendgrid.helpers.mail.Mail;

@Slf4j
public class EmailService {
    private final String senderAddress;
    private final String emailServiceConnectionString;
    private final String sendGridApiKey;

    public EmailService() {
        this.senderAddress = getEnv("EMAIL_SENDER_ADDRESS", "");
        this.emailServiceConnectionString = getEnv("EMAIL_CONNECTION_STRING", "");
        this.sendGridApiKey = getEnv("SENDGRID_API_KEY", "");
    }

    public boolean sendViaAzureCommunicationService(EmailNotificationMessage message) {
        if (emailServiceConnectionString.isBlank() || senderAddress.isBlank()) {
            log.error("EMAIL_CONNECTION_STRING or EMAIL_SENDER_ADDRESS is not configured");
            return false;
        }
        for (int attempt = 0; attempt < 3; attempt++) {
            try {
                EmailClient client = new EmailClientBuilder()
                        .connectionString(emailServiceConnectionString)
                        .buildClient();

                EmailMessage emailMessage = new EmailMessage()
                        .setSenderAddress(senderAddress)
                        .setToRecipients(message.getTo())
                        .setSubject(message.getSubject())
                        .setBodyHtml(message.getBody());

                client.beginSend(emailMessage).getFinalResult();

                log.info("Send email via ACS successful");
                return true;
            } catch (Exception e) {
                log.warn("ACS failed: {}",e.getMessage());
                if (attempt < 2) {
                    int backoffSeconds = (int) Math.pow(3, attempt);
                    try {
                        Thread.sleep(backoffSeconds * 1000L);
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                        return false;
                    }
                }
            }
        }

        return false;
    }

    public boolean sendViaSendGrid(EmailNotificationMessage message) {
        if (sendGridApiKey == null || sendGridApiKey.isBlank()) {
            log.error("SendGrid API key is not configured");
            return false;
        }

        try {
            Mail mail = new Mail(
                    new com.sendgrid.helpers.mail.objects.Email(senderAddress),
                    message.getSubject(),
                    new com.sendgrid.helpers.mail.objects.Email(message.getTo()),
                    new com.sendgrid.helpers.mail.objects.Content("text/html", message.getBody())
            );

            SendGrid sg = new SendGrid(sendGridApiKey);
            Request request = new Request();
            request.setMethod(Method.POST);
            request.setEndpoint("mail/send");
            request.setBody(mail.build());
            Response response = sg.api(request);

            int status = response.getStatusCode();
            if (status >= 200 && status < 300) {
                log.info("SendGrid email sent successfully to {} with subject {} status {}", message.getTo()
                        ,message.getSubject(),status);
                return true;
            }

            log.warn("SendGrid failed with status: {} body: {}",status,response.getBody());
            return false;
        } catch (Exception e) {
            log.warn("SendGrid failed: {}",e.getMessage());
            return false;
        }
    }

    private static String getEnv(String key, String defaultValue) {
        String value = System.getenv(key);
        return value == null ? defaultValue : value;
    }
}
