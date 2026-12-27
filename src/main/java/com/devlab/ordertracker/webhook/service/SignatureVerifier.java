package com.devlab.ordertracker.webhook.service;

import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.util.EnumMap;
import java.util.HexFormat;
import java.util.Locale;
import java.util.Map;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import com.devlab.ordertracker.webhook.domain.WebhookProvider;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@EnableConfigurationProperties(WebhookProperties.class)
class SignatureVerifier {

	private static final String ALGORITHM = "HmacSHA256";
	private static final int MIN_SECRET_BYTES = 32;

	private final Map<WebhookProvider, SecretKeySpec> keys = new EnumMap<>(WebhookProvider.class);

	SignatureVerifier(WebhookProperties properties) {
		keys.put(WebhookProvider.PAYMENT, toKey(properties.paymentSecret(), "PAYMENT_WEBHOOK_SECRET"));
		keys.put(WebhookProvider.SHIPMENT, toKey(properties.shipmentSecret(), "SHIPMENT_WEBHOOK_SECRET"));
	}

	boolean isValid(WebhookProvider provider, byte[] body, String signature) {
		if (signature == null) {
			return false;
		}
		String expected = HexFormat.of().formatHex(sign(keys.get(provider), body));
		return MessageDigest.isEqual(expected.getBytes(StandardCharsets.UTF_8),
				signature.toLowerCase(Locale.ROOT).getBytes(StandardCharsets.UTF_8));
	}

	private static SecretKeySpec toKey(String secret, String variableName) {
		byte[] bytes = secret.getBytes(StandardCharsets.UTF_8);
		if (bytes.length < MIN_SECRET_BYTES) {
			throw new IllegalStateException(variableName + " must be at least 32 characters, see .env.example");
		}
		return new SecretKeySpec(bytes, ALGORITHM);
	}

	private static byte[] sign(SecretKeySpec key, byte[] body) {
		try {
			Mac mac = Mac.getInstance(ALGORITHM);
			mac.init(key);
			return mac.doFinal(body);
		}
		catch (GeneralSecurityException ex) {
			throw new IllegalStateException("Could not calculate the webhook signature", ex);
		}
	}

}
