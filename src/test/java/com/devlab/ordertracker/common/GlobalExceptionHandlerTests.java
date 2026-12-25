package com.devlab.ordertracker.common;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@WebMvcTest(GlobalExceptionHandlerTests.SampleController.class)
@Import(GlobalExceptionHandlerTests.SampleController.class)
class GlobalExceptionHandlerTests {

	@Autowired
	private MockMvc mockMvc;

	@Test
	void returnsStatusAndCodeOfApiException() throws Exception {
		mockMvc.perform(get("/test/conflict"))
				.andExpect(status().isConflict())
				.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
				.andExpect(jsonPath("$.status").value(409))
				.andExpect(jsonPath("$.detail").value("Sample conflict"))
				.andExpect(jsonPath("$.instance").value("/test/conflict"))
				.andExpect(jsonPath("$.code").value("SAMPLE_CONFLICT"));
	}

	@Test
	void listsInvalidBodyFields() throws Exception {
		mockMvc.perform(post("/test/body").contentType(MediaType.APPLICATION_JSON).content("{\"quantity\": 0}"))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
				.andExpect(jsonPath("$.errors.length()").value(1))
				.andExpect(jsonPath("$.errors[0].field").value("quantity"))
				.andExpect(jsonPath("$.errors[0].message").isNotEmpty());
	}

	@Test
	void listsInvalidParameters() throws Exception {
		mockMvc.perform(get("/test/param").param("page", "-1"))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
				.andExpect(jsonPath("$.errors[0].field").value("page"));
	}

	@Test
	void addsCodeToSpringErrors() throws Exception {
		mockMvc.perform(post("/test/body").contentType(MediaType.APPLICATION_JSON).content("{broken"))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.code").value("BAD_REQUEST"));
		mockMvc.perform(get("/test/missing"))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.code").value("NOT_FOUND"));
		mockMvc.perform(post("/test/conflict"))
				.andExpect(status().isMethodNotAllowed())
				.andExpect(jsonPath("$.code").value("METHOD_NOT_ALLOWED"));
	}

	// Daxili xətanın mətni cavaba düşməməlidir
	@Test
	void hidesDetailsOfUnexpectedErrors() throws Exception {
		mockMvc.perform(get("/test/unexpected"))
				.andExpect(status().isInternalServerError())
				.andExpect(jsonPath("$.code").value("INTERNAL_SERVER_ERROR"))
				.andExpect(content().string(not(containsString("secret"))));
	}

	@RestController
	static class SampleController {

		@GetMapping("/test/conflict")
		void conflict() {
			throw new SampleConflictException();
		}

		@PostMapping("/test/body")
		void body(@Valid @RequestBody SampleRequest request) {
		}

		@GetMapping("/test/param")
		void param(@RequestParam @Positive int page) {
		}

		@GetMapping("/test/unexpected")
		void unexpected() {
			throw new IllegalStateException("secret");
		}

	}

	record SampleRequest(@Positive int quantity) {
	}

	static class SampleConflictException extends ApiException {

		SampleConflictException() {
			super(HttpStatus.CONFLICT, "SAMPLE_CONFLICT", "Sample conflict");
		}

	}

}
