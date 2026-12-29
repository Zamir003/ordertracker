package com.devlab.ordertracker.user.security;

import java.time.Instant;
import java.util.Date;
import java.util.Optional;

import javax.crypto.SecretKey;

import com.devlab.ordertracker.user.AccessTokenVerifier;
import com.devlab.ordertracker.user.AuthenticatedUser;
import com.devlab.ordertracker.user.domain.Role;
import com.devlab.ordertracker.user.domain.User;
import com.devlab.ordertracker.user.web.TokenResponse;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import org.springframework.stereotype.Service;

@Service
public class TokenService implements AccessTokenVerifier {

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

	@Override
	public Optional<AuthenticatedUser> verifyAccessToken(String token) {
		return verify(token).map(user -> new AuthenticatedUser(user.id(), user.role() == Role.ADMIN, user.expiresAt()));
	}

	Optional<TokenUser> verify(String token) {
		try {
			Claims claims = Jwts.parser().verifyWith(secretKey).build().parseSignedClaims(token).getPayload();
			return Optional.of(new TokenUser(
					Long.valueOf(claims.getSubject()), Role.valueOf(claims.get("role", String.class)),
					claims.getExpiration().toInstant()));
		}
		catch (JwtException | IllegalArgumentException | NullPointerException ex) {
			return Optional.empty();
		}
	}

}
