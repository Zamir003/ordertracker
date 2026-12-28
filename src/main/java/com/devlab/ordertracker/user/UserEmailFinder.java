package com.devlab.ordertracker.user;

import java.util.Optional;

/**
 * Digər modullar istifadəçinin e-poçt ünvanını yalnız bu interfeys vasitəsilə öyrənir.
 */
public interface UserEmailFinder {

	/**
	 * İstifadəçi tapılmasa, boş nəticə qayıdır.
	 */
	Optional<String> findEmail(Long userId);

}
