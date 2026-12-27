package com.devlab.ordertracker.webhook.web;

import java.io.IOException;

import com.devlab.ordertracker.webhook.service.WebhookService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/webhooks")
@Tag(name = "Webhooks")
@SecurityRequirements
class WebhookController {

	private static final int MAX_PAYLOAD_BYTES = 64 * 1024;

	private final WebhookService webhookService;

	WebhookController(WebhookService webhookService) {
		this.webhookService = webhookService;
	}

	@PostMapping(path = "/payment", consumes = MediaType.APPLICATION_JSON_VALUE)
	@ResponseStatus(HttpStatus.ACCEPTED)
	@Operation(summary = "Receive a payment event",
			description = "Returns 202 when the event is saved, the order is updated asynchronously. "
					+ "A duplicate event also gets 202 but is not processed again. "
					+ "Returns 401 if the signature is missing or invalid",
			requestBody = @RequestBody(required = true, content = @Content(
					mediaType = MediaType.APPLICATION_JSON_VALUE,
					schema = @Schema(implementation = PaymentEventRequest.class))))
	void receivePayment(
			@Parameter(description = "HMAC-SHA256 of the raw request body as a hex string")
			@RequestHeader(name = "X-Signature", required = false) String signature,
			HttpServletRequest request) throws IOException {
		webhookService.receivePayment(readBody(request), signature);
	}

	// Endpoint açıqdır, ona görə limitdən artıq məlumat yaddaşa oxunmur
	private static byte[] readBody(HttpServletRequest request) throws IOException {
		byte[] body = request.getInputStream().readNBytes(MAX_PAYLOAD_BYTES + 1);
		if (body.length > MAX_PAYLOAD_BYTES) {
			throw new PayloadTooLargeException();
		}
		return body;
	}

}
