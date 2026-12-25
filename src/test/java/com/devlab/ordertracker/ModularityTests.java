package com.devlab.ordertracker;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.modulith.core.ApplicationModules;

class ModularityTests {

	private final ApplicationModules modules = ApplicationModules.of(OrdertrackerApplication.class);

	// Bütün modulların Modulith tərəfindən tanındığını yoxlayır
	@Test
	void detectsAllModules() {
		assertThat(modules.stream().map(module -> module.getIdentifier().toString()))
				.containsExactlyInAnyOrder("common", "user", "order", "webhook", "notification");
	}

	// Modullar arasında icazəsiz və ya dövri asılılıq varsa, test uğursuz olur
	@Test
	void verifiesModuleBoundaries() {
		modules.verify();
	}

}
