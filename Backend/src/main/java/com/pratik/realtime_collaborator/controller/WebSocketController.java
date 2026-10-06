package com.pratik.realtime_collaborator.controller;

import com.pratik.realtime_collaborator.socket.CollaborationSocketHandler;
import org.jspecify.annotations.Nullable;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;
import org.springframework.web.socket.server.HandshakeInterceptor;

import java.util.Map;

@Configuration
@EnableWebSocket
public class WebSocketController implements WebSocketConfigurer {
    private final CollaborationSocketHandler collaborationSocketHandler;



    public WebSocketController(CollaborationSocketHandler collaborationSocketHandler) {
        this.collaborationSocketHandler = collaborationSocketHandler;
    }




    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        registry.addHandler(collaborationSocketHandler,"/ws/raw")
                .setAllowedOrigins("*")
                .addInterceptors(new HandshakeInterceptor() {
                    @Override
                    public boolean beforeHandshake(ServerHttpRequest request, ServerHttpResponse response, WebSocketHandler wsHandler, Map<String, Object> attributes) throws Exception {
                        attributes.put("ip", request.getRemoteAddress());
                        System.out.println(attributes.values());
                        return true;
                    }

                    @Override
                    public void afterHandshake(ServerHttpRequest request, ServerHttpResponse response, WebSocketHandler wsHandler, @Nullable Exception exception) {
                        System.out.println("Handshake Done Successfully !! ");
                    }
                });

    }
}
