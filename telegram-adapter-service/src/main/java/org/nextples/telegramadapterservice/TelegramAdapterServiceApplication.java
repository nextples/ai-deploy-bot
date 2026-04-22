package org.nextples.telegramadapterservice;

import org.nextples.telegramadapterservice.config.IntentProcessorClientProperties;
import org.nextples.telegramadapterservice.config.TelegramBotProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
@EnableConfigurationProperties({
        TelegramBotProperties.class,
        IntentProcessorClientProperties.class
})
public class TelegramAdapterServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(TelegramAdapterServiceApplication.class, args);
    }
}
