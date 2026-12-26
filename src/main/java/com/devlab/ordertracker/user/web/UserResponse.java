package com.devlab.ordertracker.user.web;

import com.devlab.ordertracker.user.domain.Role;
import com.devlab.ordertracker.user.domain.User;

record UserResponse(Long id, String email, Role role) {

	static UserResponse from(User user) {
		return new UserResponse(user.getId(), user.getEmail(), user.getRole());
	}

}
