package com.ssk.order.config;

import com.ssk.event.LocalEventBus;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class EventBusConfig {

    @Bean
    public LocalEventBus localEventBus() {
        return new LocalEventBus(512);
    }
}
