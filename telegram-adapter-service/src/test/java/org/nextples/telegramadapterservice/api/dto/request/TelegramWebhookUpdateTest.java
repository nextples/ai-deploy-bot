package org.nextples.telegramadapterservice.api.dto.request;

import static org.assertj.core.api.Assertions.assertThat;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

class TelegramWebhookUpdateTest {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void shouldDeserializeStructuredTelegramPayload() throws Exception {
        String payload = """
                {
                  "update_id": 987654321,
                  "message": {
                    "message_id": 3003,
                    "date": 1744720000,
                    "text": "link gitlab",
                    "reply_to_message": { "message_id": 3002 },
                    "from": { "id": 1001 },
                    "chat": { "id": 2002, "type": "private" }
                  }
                }
                """;

        TelegramWebhookUpdate update = objectMapper.readValue(payload, TelegramWebhookUpdate.class);

        assertThat(update.getUpdateId()).isEqualTo(987654321L);
        assertThat(update.getMessage()).isNotNull();
        assertThat(update.getMessage().getMessageId()).isEqualTo(3003L);
        assertThat(update.getMessage().getReplyToMessage().getMessageId()).isEqualTo(3002L);
        assertThat(update.getMessage().getChat().getType()).isEqualTo("private");
    }
}
