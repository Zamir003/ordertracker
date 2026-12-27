package com.devlab.ordertracker;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.HexFormat;
import java.util.Objects;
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

@SpringBootTest(properties = {
		"app.webhook.payment-secret=" + WebhookTests.PAYMENT_SECRET,
		"app.webhook.shipment-secret=" + WebhookTests.SHIPMENT_SECRET
})
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class WebhookTests {

	static final String PAYMENT_SECRET = "test-payment-secret-0123456789-0123456789";
	static final String SHIPMENT_SECRET = "test-shipment-secret-0123456789-0123456789";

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
						.header("X-Signature", sign(body, PAYMENT_SECRET))
						.content(body))
				.andExpect(status().isAccepted());

		// Yoxlama: emal ayrı thread-də getdiyi üçün nəticə 5 saniyəyə qədər gözlənilir
		await().atMost(Duration.ofSeconds(5))
				.untilAsserted(() -> assertThat(findLogStatus("evt_test_1")).isEqualTo("PROCESSED"));
		Order paidOrder = orderRepository.findById(orderId).orElseThrow();
		assertThat(paidOrder.getStatus()).isEqualTo(OrderStatus.PAID);
	}

	@Test
	void shippedEventMarksPaidOrderAsShipped() throws Exception {
		Order newOrder = new Order(1L);
		newOrder.addItem("Keyboard", new BigDecimal("50.00"), 1);
		// Yalnız ödənilmiş sifariş göndərilə bilər, ödənişin özünü isə yuxarıdakı test yoxlayır
		newOrder.changeStatus(OrderStatus.PAID);
		Long orderId = orderRepository.save(newOrder).getId();
		String body = """
				{"eventId":"evt_test_2","type":"shipment.shipped","orderId":%d,"occurredAt":"2026-12-28T11:00:00Z"}"""
				.formatted(orderId);

		mockMvc.perform(post("/api/webhooks/shipment")
						.contentType(MediaType.APPLICATION_JSON)
						.header("X-Signature", sign(body, SHIPMENT_SECRET))
						.content(body))
				.andExpect(status().isAccepted());

		await().atMost(Duration.ofSeconds(5))
				.untilAsserted(() -> assertThat(findLogStatus("evt_test_2")).isEqualTo("PROCESSED"));
		Order shippedOrder = orderRepository.findById(orderId).orElseThrow();
		assertThat(shippedOrder.getStatus()).isEqualTo(OrderStatus.SHIPPED);
	}

	@Test
	void paymentWithInvalidSignatureIsRejected() throws Exception {
		Order newOrder = new Order(1L);
		newOrder.addItem("Keyboard", new BigDecimal("50.00"), 1);
		Long orderId = orderRepository.save(newOrder).getId();
		int rejectedBefore = countRejectedPayments();
		String body = """
				{"eventId":"evt_test_3","type":"payment.succeeded","orderId":%d,"occurredAt":"2026-12-28T12:00:00Z"}"""
				.formatted(orderId);

		// Mesaj düzgündür, amma göndəriş sisteminin açarı ilə imzalanıb
		mockMvc.perform(post("/api/webhooks/payment")
						.contentType(MediaType.APPLICATION_JSON)
						.header("X-Signature", sign(body, SHIPMENT_SECRET))
						.content(body))
				.andExpect(status().isUnauthorized());

		// Rədd edilən mesajın eventId-si jurnala yazılmır, ona görə yazıların sayı müqayisə olunur
		assertThat(countRejectedPayments()).isEqualTo(rejectedBefore + 1);
		Order unchangedOrder = orderRepository.findById(orderId).orElseThrow();
		assertThat(unchangedOrder.getStatus()).isEqualTo(OrderStatus.PENDING_PAYMENT);
	}

	private int countRejectedPayments() {
		return Objects.requireNonNull(jdbcTemplate.queryForObject(
				"SELECT count(*) FROM webhook_logs WHERE provider = 'PAYMENT' AND status = 'REJECTED'", Integer.class));
	}

	private String findLogStatus(String eventId) {
		return jdbcTemplate.queryForObject("SELECT status FROM webhook_logs WHERE event_id = ?", String.class, eventId);
	}

	// Xarici sistemin edəcəyi işi təkrarlayır: mesajı onun gizli açarı ilə imzalayır
	private static String sign(String body, String secret) throws Exception {
		Mac mac = Mac.getInstance("HmacSHA256");
		mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
		return HexFormat.of().formatHex(mac.doFinal(body.getBytes(StandardCharsets.UTF_8)));
	}

}
