package com.devlab.ordertracker.user.service;

import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Optional;

import com.devlab.ordertracker.user.domain.Role;
import com.devlab.ordertracker.user.domain.User;
import com.devlab.ordertracker.user.domain.UserRepository;
import com.devlab.ordertracker.user.security.TokenService;
import com.devlab.ordertracker.user.web.TokenResponse;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

	private static final int BCRYPT_MAX_BYTES = 72;

	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;
	private final TokenService tokenService;
	private final String dummyHash;

	AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, TokenService tokenService) {
		this.userRepository = userRepository;
		this.passwordEncoder = passwordEncoder;
		this.tokenService = tokenService;
		this.dummyHash = passwordEncoder.encode("dummy");
	}

	public User register(String email, String password) {
		if (exceedsBcryptLimit(password)) {
			throw new PasswordTooLongException();
		}
		String normalizedEmail = normalize(email);
		if (userRepository.existsByEmail(normalizedEmail)) {
			throw new EmailAlreadyUsedException();
		}
		try {
			return userRepository.saveAndFlush(
					new User(normalizedEmail, passwordEncoder.encode(password), Role.USER));
		}
		catch (DataIntegrityViolationException ex) {
			// İki eyni sorğu eyni anda gəlsə, ikincisini bazadakı UNIQUE qaydası dayandırır
			throw new EmailAlreadyUsedException();
		}
	}

	public TokenResponse login(String email, String password) {
		Optional<User> user = userRepository.findByEmail(normalize(email));
		// İstifadəçi tapılmasa da hash yoxlanır ki, cavabın sürətindən e-poçtun mövcudluğu bilinməsin
		boolean passwordMatches = passwordEncoder.matches(password, user.map(User::getPasswordHash).orElse(dummyHash));
		if (user.isEmpty() || !passwordMatches) {
			throw new InvalidCredentialsException();
		}
		return tokenService.createToken(user.get());
	}

	static boolean exceedsBcryptLimit(String password) {
		return password.getBytes(StandardCharsets.UTF_8).length > BCRYPT_MAX_BYTES;
	}

	static String normalize(String email) {
		return email.toLowerCase(Locale.ROOT);
	}

}
