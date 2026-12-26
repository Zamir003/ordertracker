package com.devlab.ordertracker.user.security;

import com.devlab.ordertracker.user.domain.Role;

record TokenUser(Long id, Role role) {
}
