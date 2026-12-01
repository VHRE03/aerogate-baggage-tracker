package com.aerogate.baggage.producer;

import com.aerogate.baggage.config.KafkaTopics;
import com.aerogate.baggage.event.BaggageCheckedInEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Component;

import java.util.Objects;
import java.util.concurrent.CompletableFuture;

@Component
public class CheckInProducer {

    private static final Logger log = LoggerFactory.getLogger(CheckInProducer.class);

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public CheckInProducer(KafkaTemplate<String, Object> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public CompletableFuture<SendResult<String, Object>> publish(String partitionKey, BaggageCheckedInEvent event) {
        return kafkaTemplate.send(KafkaTopics.BAGGAGE_CHECKIN, partitionKey, event)
                .whenComplete((result, ex) -> {
                    if (ex != null) {
                        log.error("[PRODUCER-ERROR] Failed to publish event | topic={} | key={}",
                                KafkaTopics.BAGGAGE_CHECKIN,
                                partitionKey,
                                ex);
                    } else {
                        var metadata = result.getRecordMetadata();
                        log.info("[PRODUCER-SENT] topic={} | key={} | partition={} | offset={}",
                                metadata.topic(),
                                partitionKey,
                                metadata.partition(),
                                metadata.offset());
                    }
                });
    }
}
