package com.aerogate.baggage.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.apache.kafka.common.config.TopicConfig;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

import java.time.Duration;

@Configuration
public class KafkaTopicConfig {

    private static final String BAGGAGE_RETENTION_MS = String.valueOf(Duration.ofDays(7).toMillis());
    private static final String FLIGHT_ALERT_RETENTION_MS = String.valueOf(Duration.ofHours(24).toMillis());

    @Bean
    public NewTopic baggageCheckinTopic() {
        return TopicBuilder.name(KafkaTopics.BAGGAGE_CHECKIN)
                .partitions(3)
                .replicas(1)
                .config(TopicConfig.RETENTION_MS_CONFIG, BAGGAGE_RETENTION_MS)
                .config(TopicConfig.CLEANUP_POLICY_CONFIG, TopicConfig.CLEANUP_POLICY_DELETE)
                .build();
    }

    @Bean
    public NewTopic baggageSecurityScansTopic() {
        return TopicBuilder.name(KafkaTopics.BAGGAGE_SECURITY_SCANS)
                .partitions(3)
                .replicas(1)
                .config(TopicConfig.RETENTION_MS_CONFIG, BAGGAGE_RETENTION_MS)
                .config(TopicConfig.CLEANUP_POLICY_CONFIG, TopicConfig.CLEANUP_POLICY_DELETE)
                .build();
    }

    @Bean
    public NewTopic baggageSortingTopic() {
        return TopicBuilder.name(KafkaTopics.BAGGAGE_SORTING)
                .partitions(3)
                .replicas(1)
                .config(TopicConfig.RETENTION_MS_CONFIG, BAGGAGE_RETENTION_MS)
                .config(TopicConfig.CLEANUP_POLICY_CONFIG, TopicConfig.CLEANUP_POLICY_DELETE)
                .build();
    }

    @Bean
    public NewTopic baggageLoadingTopic() {
        return TopicBuilder.name(KafkaTopics.BAGGAGE_LOADING)
                .partitions(3)
                .replicas(1)
                .config(TopicConfig.RETENTION_MS_CONFIG, BAGGAGE_RETENTION_MS)
                .config(TopicConfig.CLEANUP_POLICY_CONFIG, TopicConfig.CLEANUP_POLICY_DELETE)
                .build();
    }

    @Bean
    public NewTopic baggageClaimTopic() {
        return TopicBuilder.name(KafkaTopics.BAGGAGE_CLAIM)
                .partitions(3)
                .replicas(1)
                .config(TopicConfig.RETENTION_MS_CONFIG, BAGGAGE_RETENTION_MS)
                .config(TopicConfig.CLEANUP_POLICY_CONFIG, TopicConfig.CLEANUP_POLICY_DELETE)
                .build();
    }

    @Bean
    public NewTopic flightOperationalAlertsTopic() {
        return TopicBuilder.name(KafkaTopics.FLIGHT_OPERATIONAL_ALERTS)
                .partitions(2)
                .replicas(1)
                .config(TopicConfig.RETENTION_MS_CONFIG, FLIGHT_ALERT_RETENTION_MS)
                .config(TopicConfig.CLEANUP_POLICY_CONFIG, TopicConfig.CLEANUP_POLICY_DELETE)
                .build();
    }
}
