package com.devlab.ordertracker.webhook.service;

import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.Locale;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@EnableConfigurationProperties(WebhookProperties.class)
class SignatureVerifier {

	private static final String ALGORITHM = "HmacSHA256";
	private static final int MIN_SECRET_BYTES = 32;

	private final SecretKeySpec paymentKey;

	SignatureVerifier(WebhookProperties properties) {
		byte[] secret = properties.paymentSecret().getBytes(StandardCharsets.UTF_8);
		if (secret.length < MIN_SECRET_BYTES) {
			throw new IllegalStateException(
					"PAYMENT_WEBHOOK_SECRET must be at least 32 characters, see .env.example");
		}
		this.paymentKey = new SecretKeySpec(secret, ALGORITHM);
	}

	boolean isValidPayment(byte[] body, String signature) {
		if (signature == null) {
			return false;
		}
		String expected = HexFormat.of().formatHex(sign(body));
		return MessageDigest.isEqual(expected.getBytes(StandardCharsets.UTF_8),
				signature.toLowerCase(Locale.ROOT).getBytes(StandardCharsets.UTF_8));
	}

	private byte[] sign(byte[] body) {
		try {
			Mac mac = Mac.getInstance(ALGORITHM);
			mac.init(paymentKey);
			return mac.doFinal(body);
		}
		catch (GeneralSecurityException ex) {
			throw new IllegalStateException("Could not calculate the webhook signature", ex);
		}
	}

}
