package com.gatekeeper.smartgatewayservice.event;

import com.gatekeeper.smartgatewayservice.service.GatewayConfigurationLoader;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@RequiredArgsConstructor
@Component
public class ConfigurationEventConsumer {

    public final GatewayConfigurationLoader gatewayConfigurationLoader;

    @KafkaListener(topics = "${gateway.kafka.configuration-topic}", groupId = "${gateway.kafka.configuration-group}")
    public void consume(String event) {
        System.out.println("Received configuration event: " + event);
        gatewayConfigurationLoader.refresh();
        System.out.println("Configuration refreshed successfully." + event);
    }
}
