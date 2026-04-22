package org.nextples.telegramadapterservice.api.controller;

import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.nextples.telegramadapterservice.application.service.HandleTelegramWebhookService;
import org.nextples.telegramadapterservice.common.util.TelegramHeaderNames;
import org.nextples.telegramadapterservice.domain.exception.WebhookAuthenticationException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(TelegramWebhookController.class)
class TelegramWebhookControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private HandleTelegramWebhookService handleTelegramWebhookService;

    @Test
    void shouldAcceptWebhookUpdate() throws Exception {
        doNothing().when(handleTelegramWebhookService).handle(org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.eq("secret"), org.mockito.ArgumentMatchers.eq("corr-1"));

        mockMvc.perform(post("/api/v1/telegram/webhook")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header(TelegramHeaderNames.X_TELEGRAM_WEBHOOK_SECRET, "secret")
                        .header(TelegramHeaderNames.X_CORRELATION_ID, "corr-1")
                        .content("""
                                {
                                  "update_id": 1,
                                  "message": {
                                    "message_id": 2,
                                    "date": 1744720000,
                                    "text": "/help",
                                    "from": { "id": 1001 },
                                    "chat": { "id": 2002 }
                                  }
                                }
                                """))
                .andExpect(status().isOk());

        verify(handleTelegramWebhookService).handle(org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.eq("secret"), org.mockito.ArgumentMatchers.eq("corr-1"));
    }

    @Test
    void shouldReturnForbiddenForInvalidWebhookSecret() throws Exception {
        doThrow(new WebhookAuthenticationException("Invalid Telegram webhook secret."))
                .when(handleTelegramWebhookService)
                .handle(org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.eq("wrong"), org.mockito.ArgumentMatchers.isNull());

        mockMvc.perform(post("/api/v1/telegram/webhook")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header(TelegramHeaderNames.X_TELEGRAM_WEBHOOK_SECRET, "wrong")
                        .content("""
                                {
                                  "message": {
                                    "message_id": 2,
                                    "date": 1744720000,
                                    "text": "/help",
                                    "from": { "id": 1001 },
                                    "chat": { "id": 2002 }
                                  }
                                }
                                """))
                .andExpect(status().isForbidden());
    }
}
