package com.ecommerce.common.messaging;

import com.ecommerce.common.messaging.config.KafkaConfig;
import com.ecommerce.common.messaging.event.EventPublisher;
import com.ecommerce.common.messaging.event.KafkaEventPublisher;
import com.ecommerce.common.messaging.event.NoOpEventPublisher;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.kafka.core.KafkaTemplate;

@AutoConfiguration
public class MessagingAutoConfiguration {

    @ConditionalOnProperty(name = "kafka.enabled", havingValue = "true", matchIfMissing = true)
    @Import(KafkaConfig.class)
    static class KafkaMessagingConfiguration {

        @Bean
        public EventPublisher eventPublisher(
                KafkaTemplate<String, String> kafkaTemplate,
                ObjectMapper kafkaObjectMapper,
                @Value("${spring.application.name:unknown}") String serviceName) {
            return new KafkaEventPublisher(kafkaTemplate, kafkaObjectMapper, serviceName);
        }
    }

    @ConditionalOnProperty(name = "kafka.enabled", havingValue = "false")
    static class NoOpMessagingConfiguration {

        @Bean
        public EventPublisher eventPublisher() {
            return new NoOpEventPublisher();
        }
    }
}
