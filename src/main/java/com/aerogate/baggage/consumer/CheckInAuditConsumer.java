package com.aerogate.baggage.consumer;

import com.aerogate.baggage.config.KafkaTopics;
import com.aerogate.baggage.event.BaggageCheckedInEvent;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;

@Component
public class CheckInAuditConsumer {

    private static final Logger log = LoggerFactory.getLogger(CheckInAuditConsumer.class);
    private static final String CONSUMER_GROUP_ID = "aerogate-audit-group";
    private static final String HEADER_TYPE_ID = "__TypeId__";

    @KafkaListener(topics = KafkaTopics.BAGGAGE_CHECKIN, groupId = CONSUMER_GROUP_ID)
    public void onBaggageCheckedIn(
            ConsumerRecord<String, BaggageCheckedInEvent> record,
            @Header(KafkaHeaders.RECEIVED_PARTITION) int partition,
            @Header(KafkaHeaders.OFFSET) long offset,
            @Header(name = HEADER_TYPE_ID, required = false) String typeId
    ) {
        BaggageCheckedInEvent event = record.value();

        log.info("[AUDIT-CONSUMER] group={} | key={} | partition={} | offset={} | brokerTs={} | typeId={} | eventId={} | bagTagId={} | flight={} | weight={}kg",
                CONSUMER_GROUP_ID,
                record.key(),
                partition,
                offset,
                record.timestamp(),
                typeId,
                event.eventId(),
                event.bagTagId(),
                event.flightNumber(),
                event.weightKg());
    }
}
