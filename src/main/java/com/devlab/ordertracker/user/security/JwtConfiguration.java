package com.devlab.ordertracker.user.security;

import javax.crypto.SecretKey;

import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.io.DecodingException;
import io.jsonwebtoken.security.Keys;
import io.jsonwebtoken.security.WeakKeyException;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
@EnableConfigurationProperties(JwtProperties.class)
class JwtConfiguration {

	@Bean
	SecretKey jwtSecretKey(JwtProperties properties) {
		try {
			return Keys.hmacShaKeyFor(Decoders.BASE64.decode(properties.secret()));
		}
		catch (DecodingException | WeakKeyException ex) {
			throw new IllegalStateException(
					"JWT_SECRET must be a Base64 value of at least 32 bytes, see .env.example", ex);
		}
	}

}
