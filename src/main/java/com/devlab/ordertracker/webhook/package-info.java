/**
 * Webhook modulu: ödəniş və çatdırılma hadisələrinin qəbulu və jurnalı.
 */
@ApplicationModule(displayName = "Webhook", allowedDependencies = {"common", "order"})
package com.devlab.ordertracker.webhook;

import org.springframework.modulith.ApplicationModule;
