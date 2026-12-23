package com.gatekeeper.smartgatewayservice.service;

import com.gatekeeper.smartgatewayservice.client.ManagementApiClient;
import com.gatekeeper.smartgatewayservice.dto.GatewayRoute;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.util.List;

@RequiredArgsConstructor
@Component
public class GatewayConfigurationLoader implements ApplicationRunner {

    private final ManagementApiClient managementApiClient;

    @Override
    public void run(ApplicationArguments args) throws Exception {
        refresh();
    }

    public void refresh() {
        List<GatewayRoute> routes = managementApiClient.fetchAllRoutes();

        for (GatewayRoute route : routes) {
            System.out.println("Route : " + route.getTargetPathPrefix());
        }
    }
}