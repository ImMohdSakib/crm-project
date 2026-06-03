package com.sakib.crm.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.*;

@Configuration
@EnableWebSocketMessageBroker
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

    @Override
    public void configureMessageBroker(MessageBrokerRegistry config) {
        config.enableSimpleBroker("/topic"); // Messages yahan se broadcast honge
        config.setApplicationDestinationPrefixes("/app"); // Client is prefix par message bhejega
    }

    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        // Client is URL par connect hoga
        registry.addEndpoint("/ws-chat").withSockJS();
    }
}
