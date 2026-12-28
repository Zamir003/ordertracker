package com.devlab.ordertracker.webhook.service;

/**
 * Webhook jurnala yazılanda yayılan daxili event. Emal bitməyibsə, tətbiq yenidən başlayanda təkrar göndərilir.
 */
record WebhookReceived(Long logId) {
}
