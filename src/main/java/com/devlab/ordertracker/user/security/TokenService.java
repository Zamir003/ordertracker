package com.devlab.ordertracker.user.security;

import java.time.Instant;
import java.util.Date;

import javax.crypto.SecretKey;

import com.devlab.ordertracker.user.domain.User;
import com.devlab.ordertracker.user.web.TokenResponse;
import io.jsonwebtoken.Jwts;
import org.springframework.stereotype.Service;

@Service
public class TokenService {

	private final SecretKey secretKey;
	private final JwtProperties properties;

	TokenService(SecretKey secretKey, JwtProperties properties) {
		this.secretKey = secretKey;
		this.properties = properties;
	}

	public TokenResponse createToken(User user) {
		Instant now = Instant.now();
		String token = Jwts.builder()
				.subject(user.getId().toString())
				.claim("role", user.getRole().name())
				.issuedAt(Date.from(now))
				.expiration(Date.from(now.plus(properties.expiration())))
				.signWith(secretKey, Jwts.SIG.HS256)
				.compact();
		return new TokenResponse(token, "Bearer", properties.expiration().toSeconds());
	}

}
