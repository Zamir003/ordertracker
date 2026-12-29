package com.devlab.ordertracker.notification.web;

import com.devlab.ordertracker.common.WebProperties;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;
import org.springframework.messaging.simp.config.ChannelRegistration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.scheduling.TaskScheduler;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketTransportRegistration;

@Configuration(proxyBeanMethods = false)
@EnableWebSocketMessageBroker
class WebSocketConfiguration implements WebSocketMessageBrokerConfigurer {

	private static final long HEARTBEAT_MILLIS = 10_000;

	private final WebProperties webProperties;
	private final StompSecurityInterceptor securityInterceptor;
	private final WebSocketSessionExpiry sessionExpiry;
	private final TaskScheduler scheduler;

	WebSocketConfiguration(WebProperties webProperties, StompSecurityInterceptor securityInterceptor,
			WebSocketSessionExpiry sessionExpiry,
			@Lazy @Qualifier("messageBrokerTaskScheduler") TaskScheduler scheduler) {
		this.webProperties = webProperties;
		this.securityInterceptor = securityInterceptor;
		this.sessionExpiry = sessionExpiry;
		this.scheduler = scheduler;
	}

	@Override
	public void registerStompEndpoints(StompEndpointRegistry registry) {
		registry.addEndpoint("/ws").setAllowedOrigins(webProperties.allowedOrigins().toArray(String[]::new));
	}

	@Override
	public void configureMessageBroker(MessageBrokerRegistry registry) {
		// Heartbeat: siqnal kəsiləndə qopmuş bağlantı aşkarlanır və bağlanır
		registry.enableSimpleBroker("/queue", "/topic")
				.setTaskScheduler(scheduler)
				.setHeartbeatValue(new long[] {HEARTBEAT_MILLIS, HEARTBEAT_MILLIS});
	}

	@Override
	public void configureClientInboundChannel(ChannelRegistration registration) {
		registration.interceptors(securityInterceptor);
	}

	@Override
	public void configureWebSocketTransport(WebSocketTransportRegistration registration) {
		registration.addDecoratorFactory(sessionExpiry);
	}

}
