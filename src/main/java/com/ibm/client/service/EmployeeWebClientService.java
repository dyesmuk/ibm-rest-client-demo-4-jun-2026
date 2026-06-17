package com.ibm.client.service;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import com.ibm.client.dto.employee.EmployeeRequest;
import com.ibm.client.dto.employee.EmployeeResponse;

import reactor.core.publisher.Mono;

/**
 * Demonstrates consuming the Employee REST API using WebClient.
 *
 * WebClient is the modern, non-blocking HTTP client (Spring 5+).
 * It is built on Project Reactor and supports both reactive (Flux/Mono)
 * and synchronous (block()) usage patterns.
 *
 * Pattern used here:
 *   - retrieve()        → simpler path; auto-throws on 4xx/5xx
 *   - bodyToMono()      → deserialize single object
 *   - bodyToFlux()      → deserialize a stream of objects
 *   - .block()          → subscribe and block to get the result synchronously
 *     (suitable in a non-reactive controller / service layer)
 */
@Service
public class EmployeeWebClientService {

	private static final Logger LOG = LoggerFactory.getLogger(EmployeeWebClientService.class);

	private final WebClient webClient;

	public EmployeeWebClientService(WebClient webClient) {
		this.webClient = webClient;
	}

	// -----------------------------------------------------------------------
	// GET /api/v1/employees
	// -----------------------------------------------------------------------

	public List<EmployeeResponse> getAllEmployees() {
		LOG.info("[WebClient] GET /");

		return webClient.get()
				.uri("/")
				.retrieve()
				.bodyToFlux(EmployeeResponse.class)
				.collectList()
				.block();
	}

	// -----------------------------------------------------------------------
	// GET /api/v1/employees/{id}
	// -----------------------------------------------------------------------

	public EmployeeResponse getEmployeeById(String id) {
		LOG.info("[WebClient] GET /{}", id);

		return webClient.get()
				.uri("/{id}", id)
				.retrieve()
				.bodyToMono(EmployeeResponse.class)
				.block();
	}

	// -----------------------------------------------------------------------
	// GET /api/v1/employees/email?email=...
	// -----------------------------------------------------------------------

	public EmployeeResponse getEmployeeByEmail(String email) {
		LOG.info("[WebClient] GET /email?email={}", email);

		return webClient.get()
				.uri(uriBuilder -> uriBuilder
						.path("/email")
						.queryParam("email", email)
						.build())
				.retrieve()
				.bodyToMono(EmployeeResponse.class)
				.block();
	}

	// -----------------------------------------------------------------------
	// GET /api/v1/employees/search?firstName=...
	// -----------------------------------------------------------------------

	public List<EmployeeResponse> getEmployeesByFirstName(String firstName) {
		LOG.info("[WebClient] GET /search?firstName={}", firstName);

		return webClient.get()
				.uri(uriBuilder -> uriBuilder
						.path("/search")
						.queryParam("firstName", firstName)
						.build())
				.retrieve()
				.bodyToFlux(EmployeeResponse.class)
				.collectList()
				.block();
	}

	// -----------------------------------------------------------------------
	// GET /api/v1/employees/search/{firstName}  (PathVariable variant)
	// -----------------------------------------------------------------------

	public List<EmployeeResponse> getEmployeesByFirstNamePath(String firstName) {
		LOG.info("[WebClient] GET /search/{}", firstName);

		return webClient.get()
				.uri("/search/{firstName}", firstName)
				.retrieve()
				.bodyToFlux(EmployeeResponse.class)
				.collectList()
				.block();
	}

	// -----------------------------------------------------------------------
	// POST /api/v1/employees
	// -----------------------------------------------------------------------

	public EmployeeResponse createEmployee(EmployeeRequest request) {
		LOG.info("[WebClient] POST /");

		return webClient.post()
				.uri("/")
				.bodyValue(request)
				.retrieve()
				.onStatus(status -> status == HttpStatus.CREATED,
						response -> Mono.empty()) // 201 is success; suppress as error
				.bodyToMono(EmployeeResponse.class)
				.block();
	}

	// -----------------------------------------------------------------------
	// PUT /api/v1/employees/{id}
	// -----------------------------------------------------------------------

	public EmployeeResponse updateEmployee(String id, EmployeeRequest request) {
		LOG.info("[WebClient] PUT /{}", id);

		return webClient.put()
				.uri("/{id}", id)
				.bodyValue(request)
				.retrieve()
				.bodyToMono(EmployeeResponse.class)
				.block();
	}

	// -----------------------------------------------------------------------
	// DELETE /api/v1/employees/{id}
	// -----------------------------------------------------------------------

	public void deleteEmployee(String id) {
		LOG.info("[WebClient] DELETE /{}", id);

		webClient.delete()
				.uri("/{id}", id)
				.retrieve()
				.toBodilessEntity()  // 204 No Content — no body expected
				.block();

		LOG.info("[WebClient] Employee {} deleted (204 No Content)", id);
	}

	// -----------------------------------------------------------------------
	// Reactive (non-blocking) variant — returns Mono/Flux directly
	// -----------------------------------------------------------------------
	// Uncomment and use these when your calling layer is also reactive.
	//
	// public Mono<EmployeeResponse> getEmployeeByIdReactive(String id) {
	//     return webClient.get()
	//             .uri("/{id}", id)
	//             .retrieve()
	//             .bodyToMono(EmployeeResponse.class);
	// }
	//
	// public Flux<EmployeeResponse> getAllEmployeesReactive() {
	//     return webClient.get()
	//             .uri("/")
	//             .retrieve()
	//             .bodyToFlux(EmployeeResponse.class);
	// }
}
