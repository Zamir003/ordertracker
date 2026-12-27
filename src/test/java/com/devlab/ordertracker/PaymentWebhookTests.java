package com.devlab.ordertracker;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.HexFormat;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import com.devlab.ordertracker.order.OrderStatus;
import com.devlab.ordertracker.order.domain.Order;
import com.devlab.ordertracker.order.domain.OrderRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest(properties = "app.webhook.payment-secret=" + PaymentWebhookTests.SECRET)
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class PaymentWebhookTests {

	static final String SECRET = "test-payment-secret-0123456789-0123456789";

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private OrderRepository orderRepository;

	@Autowired
	private JdbcTemplate jdbcTemplate;

	@Test
	void successfulPaymentMarksOrderAsPaid() throws Exception {
		Order newOrder = new Order(1L);
		newOrder.addItem("Keyboard", new BigDecimal("50.00"), 1);
		Long orderId = orderRepository.save(newOrder).getId();
		String body = """
				{"eventId":"evt_test_1","type":"payment.succeeded","orderId":%d,"occurredAt":"2026-12-28T10:00:00Z"}"""
				.formatted(orderId);

		mockMvc.perform(post("/api/webhooks/payment")
						.contentType(MediaType.APPLICATION_JSON)
						.header("X-Signature", sign(body))
						.content(body))
				.andExpect(status().isAccepted());

		// Yoxlama: emal ayrı thread-də getdiyi üçün nəticə 5 saniyəyə qədər gözlənilir
		await().atMost(Duration.ofSeconds(5))
				.untilAsserted(() -> assertThat(findLogStatus("evt_test_1")).isEqualTo("PROCESSED"));
		Order paidOrder = orderRepository.findById(orderId).orElseThrow();
		assertThat(paidOrder.getStatus()).isEqualTo(OrderStatus.PAID);
	}

	private String findLogStatus(String eventId) {
		return jdbcTemplate.queryForObject("SELECT status FROM webhook_logs WHERE event_id = ?", String.class, eventId);
	}

	// Ödəniş sisteminin edəcəyi işi təkrarlayır: mesajı gizli açarla imzalayır
	private static String sign(String body) throws Exception {
		Mac mac = Mac.getInstance("HmacSHA256");
		mac.init(new SecretKeySpec(SECRET.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
		return HexFormat.of().formatHex(mac.doFinal(body.getBytes(StandardCharsets.UTF_8)));
	}

}
