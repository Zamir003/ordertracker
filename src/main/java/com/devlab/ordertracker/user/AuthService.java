package com.devlab.ordertracker.user;

import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Optional;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
class AuthService {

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

	User register(String email, String password) {
		// "ə", "ş" kimi hərflər 2 bayt tutur, BCrypt-in limiti isə simvolla yox, baytladır
		if (password.getBytes(StandardCharsets.UTF_8).length > BCRYPT_MAX_BYTES) {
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

	TokenResponse login(String email, String password) {
		Optional<User> user = userRepository.findByEmail(normalize(email));
		// İstifadəçi tapılmasa da hash yoxlanır ki, cavabın sürətindən e-poçtun mövcudluğu bilinməsin
		boolean passwordMatches = passwordEncoder.matches(password, user.map(User::getPasswordHash).orElse(dummyHash));
		if (user.isEmpty() || !passwordMatches) {
			throw new InvalidCredentialsException();
		}
		return tokenService.createToken(user.get());
	}

	private static String normalize(String email) {
		return email.toLowerCase(Locale.ROOT);
	}

}
