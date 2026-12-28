package com.devlab.ordertracker;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.springframework.mail.javamail.JavaMailSender;
import org.testcontainers.postgresql.PostgreSQLContainer;

import static org.mockito.Mockito.mock;

@TestConfiguration(proxyBeanMethods = false)
class TestcontainersConfiguration {

	@Bean
	@ServiceConnection
	PostgreSQLContainer postgresContainer() {
		return new PostgreSQLContainer("postgres:18-alpine");
	}

	// Testlər real email göndərməsin deyə mail göndərən obyekt saxtası ilə əvəz olunur
	@Bean
    JavaMailSender mailSender() {
		return mock(JavaMailSender.class);
	}

}
