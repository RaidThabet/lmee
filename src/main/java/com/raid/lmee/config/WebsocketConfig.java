package com.raid.lmee.config;

import com.raid.lmee.websocket.StompInboundInterceptor;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.ChannelRegistration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

import java.util.List;

@Configuration
@EnableWebSocketMessageBroker
@RequiredArgsConstructor
public class WebsocketConfig implements WebSocketMessageBrokerConfigurer {

    private final StompInboundInterceptor stompInboundInterceptor;

    @Value("${lmee.stomp.relay.host:}")
    private String relayHost;

    @Value("${lmee.stomp.relay.port:61613}")
    private int relayPort;

    @Value("${lmee.stomp.relay.login:guest}")
    private String relayLogin;

    @Value("${lmee.stomp.relay.passcode:guest}")
    private String relayPasscode;

    @Value("${lmee.stomp.relay.vhost:/}")
    private String relayVhost;

    /**
     * The handshake does not go through the servlet CORS filter, so the endpoint
     * checks the Origin header itself. Same list as {@link CorsConfig}.
     */
    @Value("${lmee.cors.allowed-origin-patterns}")
    private List<String> allowedOriginPatterns;

    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        registry.addEndpoint("/ws")
                .setAllowedOriginPatterns(allowedOriginPatterns.toArray(String[]::new));
    }

    @Override
    public void configureMessageBroker(MessageBrokerRegistry registry) {

        if (relayHost.isBlank()) {
            registry.enableSimpleBroker("/topic");
        }

        registry.enableStompBrokerRelay("/topic")
                .setRelayHost(relayHost)
                .setRelayPort(relayPort)
                .setVirtualHost(relayVhost)
                .setSystemLogin(relayLogin)
                .setSystemPasscode(relayPasscode)
                .setClientLogin(relayLogin)
                .setClientPasscode(relayPasscode)
                .setSystemHeartbeatSendInterval(10_000)
                .setSystemHeartbeatReceiveInterval(10_000);
    }

    @Override
    public void configureClientInboundChannel(ChannelRegistration registration) {
        registration.interceptors(stompInboundInterceptor);
    }

}
