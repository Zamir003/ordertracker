package com.devlab.ordertracker.user.service;

import java.util.Optional;

import com.devlab.ordertracker.user.UserEmailFinder;
import com.devlab.ordertracker.user.domain.User;
import com.devlab.ordertracker.user.domain.UserRepository;
import org.springframework.stereotype.Service;

@Service
class UserEmailService implements UserEmailFinder {

	private final UserRepository userRepository;

	UserEmailService(UserRepository userRepository) {
		this.userRepository = userRepository;
	}

	@Override
	public Optional<String> findEmail(Long userId) {
		return userRepository.findById(userId).map(User::getEmail);
	}

}
