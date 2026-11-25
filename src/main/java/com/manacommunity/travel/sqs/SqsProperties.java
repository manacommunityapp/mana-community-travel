package com.manacommunity.travel.sqs;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Data
@Configuration
@ConfigurationProperties(prefix = "app.sqs")
public class SqsProperties {
    private boolean enabled = false;
    private Queues queues = new Queues();

    @Data
    public static class Queues {
        private String mobilityEvents = "mana-mobility-events";
    }
}
