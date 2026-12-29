/**
 * Bildiriş modulu: sifariş statusu dəyişəndə asinxron e-poçt göndərir və status yeniliklərini WebSocket ilə çatdırır.
 */
@ApplicationModule(displayName = "Notification", allowedDependencies = {"common", "order", "user"})
package com.devlab.ordertracker.notification;

import org.springframework.modulith.ApplicationModule;
