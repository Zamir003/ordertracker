package com.devlab.ordertracker.user;

import java.util.Optional;

/**
 * Digər modullar JWT-nin kimə aid olduğunu yalnız bu interfeys vasitəsilə öyrənir.
 */
public interface AccessTokenVerifier {

	/**
	 * Token səhvdirsə və ya vaxtı bitibsə, boş nəticə qayıdır.
	 */
	Optional<AuthenticatedUser> verifyAccessToken(String token);

}
