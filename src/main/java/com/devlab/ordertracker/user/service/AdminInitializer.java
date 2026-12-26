package com.devlab.ordertracker.user.service;

import com.devlab.ordertracker.user.domain.Role;
import com.devlab.ordertracker.user.domain.User;
import com.devlab.ordertracker.user.domain.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@EnableConfigurationProperties(AdminProperties.class)
class AdminInitializer implements ApplicationRunner {

	private static final Logger log = LoggerFactory.getLogger(AdminInitializer.class);

	private static final int MIN_PASSWORD_LENGTH = 8;

	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;
	private final AdminProperties properties;

	AdminInitializer(UserRepository userRepository, PasswordEncoder passwordEncoder, AdminProperties properties) {
		this.userRepository = userRepository;
		this.passwordEncoder = passwordEncoder;
		this.properties = properties;
	}

	@Override
	public void run(ApplicationArguments args) {
		if (userRepository.existsByRole(Role.ADMIN)) {
			return;
		}
		if (!properties.isComplete()) {
			log.warn("No admin exists and ADMIN_EMAIL or ADMIN_PASSWORD is not set, see .env.example");
			return;
		}
		String password = properties.password();
		if (password.length() < MIN_PASSWORD_LENGTH || AuthService.exceedsBcryptLimit(password)) {
			throw new IllegalStateException("ADMIN_PASSWORD must be at least 8 characters and at most 72 bytes");
		}
		String email = AuthService.normalize(properties.email().strip());
		if (userRepository.existsByEmail(email)) {
			throw new IllegalStateException("ADMIN_EMAIL already belongs to a regular user, choose another email");
		}
		userRepository.save(new User(email, passwordEncoder.encode(password), Role.ADMIN));
		log.info("First admin created");
	}

}
