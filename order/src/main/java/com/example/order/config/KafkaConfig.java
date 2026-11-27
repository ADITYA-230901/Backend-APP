package com.example.order.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.kafka.config.TopicBuilder;

public class KafkaConfig {
    @Bean
    public NewTopic orderTopic() {

        return TopicBuilder
                .name("payment-events")
                .partitions(6)
                .replicas(3)
                .build();
    }

    @Bean
    public NewTopic paymentTopic() {

        return TopicBuilder
                .name("notification-events")
                .partitions(6)
                .replicas(3)
                .build();
    }
}
