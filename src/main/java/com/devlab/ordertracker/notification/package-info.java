/**
 * Bildiriş modulu: sifariş statusu dəyişəndə asinxron e-poçt göndərir və WebSocket bağlantılarını idarə edir.
 */
@ApplicationModule(displayName = "Notification", allowedDependencies = {"common", "order", "user"})
package com.devlab.ordertracker.notification;

import org.springframework.modulith.ApplicationModule;
