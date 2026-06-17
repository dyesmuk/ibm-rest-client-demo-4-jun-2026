package com.ibm.client.service;

import java.util.Arrays;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import com.ibm.client.dto.employee.EmployeeRequest;
import com.ibm.client.dto.employee.EmployeeResponse;

/**
 * Demonstrates consuming the Employee REST API using RestTemplate.
 *
 * RestTemplate is the classic Spring HTTP client (synchronous / blocking).
 * It is still fully supported but WebClient is preferred for new code.
 *
 * Covered endpoints:
 *   GET    /api/v1/employees                    → getAllEmployees
 *   GET    /api/v1/employees/{id}               → getEmployeeById
 *   GET    /api/v1/employees/email?email=...    → getEmployeeByEmail
 *   GET    /api/v1/employees/search?firstName=  → getEmployeesByFirstName
 *   GET    /api/v1/employees/search/{firstName} → getEmployeesByFirstNamePath
 *   POST   /api/v1/employees                    → createEmployee
 *   PUT    /api/v1/employees/{id}               → updateEmployee
 *   DELETE /api/v1/employees/{id}               → deleteEmployee
 */
@Service
public class EmployeeRestTemplateService {

	private static final Logger LOG = LoggerFactory.getLogger(EmployeeRestTemplateService.class);

	@Value("${employee.api.base-url}")
	private String baseUrl;

	private final RestTemplate restTemplate;

	public EmployeeRestTemplateService(RestTemplate restTemplate) {
		this.restTemplate = restTemplate;
	}

	// -----------------------------------------------------------------------
	// GET /api/v1/employees
	// -----------------------------------------------------------------------

	/**
	 * Using exchange() — most flexible; gives full control over method, headers,
	 * and response type via ParameterizedTypeReference (handles generics properly).
	 */
	public List<EmployeeResponse> getAllEmployees() {
		LOG.info("[RestTemplate] GET {}", baseUrl);

		ResponseEntity<List<EmployeeResponse>> response = restTemplate.exchange(
				baseUrl,
				HttpMethod.GET,
				null,
				new ParameterizedTypeReference<List<EmployeeResponse>>() {});

		LOG.info("[RestTemplate] Status: {}", response.getStatusCode());
		return response.getBody();
	}

	// -----------------------------------------------------------------------
	// GET /api/v1/employees/{id}
	// -----------------------------------------------------------------------

	/**
	 * Using getForObject() — simplest approach; returns the deserialized body directly.
	 * No access to status code or headers.
	 */
	public EmployeeResponse getEmployeeById(String id) {
		String url = baseUrl + "/{id}";
		LOG.info("[RestTemplate] GET {} (id={})", url, id);

		// URI variables can be supplied as varargs
		return restTemplate.getForObject(url, EmployeeResponse.class, id);
	}

	/**
	 * Alternate: getForEntity() — returns ResponseEntity, giving access to
	 * status code and headers alongside the body.
	 */
	public EmployeeResponse getEmployeeByIdWithEntity(String id) {
		String url = baseUrl + "/{id}";
		LOG.info("[RestTemplate] GET (entity) {} (id={})", url, id);

		ResponseEntity<EmployeeResponse> response =
				restTemplate.getForEntity(url, EmployeeResponse.class, id);

		LOG.info("[RestTemplate] Status: {}", response.getStatusCode());
		return response.getBody();
	}

	// -----------------------------------------------------------------------
	// GET /api/v1/employees/email?email=...
	// -----------------------------------------------------------------------

	/**
	 * Demonstrates building a URL with query parameters using UriComponentsBuilder.
	 * The server validates @Email and @NotBlank, so the param must be present and valid.
	 */
	public EmployeeResponse getEmployeeByEmail(String email) {
		String url = UriComponentsBuilder
				.fromHttpUrl(baseUrl + "/email")
				.queryParam("email", email)
				.toUriString();

		LOG.info("[RestTemplate] GET {}", url);
		return restTemplate.getForObject(url, EmployeeResponse.class);
	}

	// -----------------------------------------------------------------------
	// GET /api/v1/employees/search?firstName=...  (RequestParam variant)
	// -----------------------------------------------------------------------

	public List<EmployeeResponse> getEmployeesByFirstName(String firstName) {
		String url = UriComponentsBuilder
				.fromHttpUrl(baseUrl + "/search")
				.queryParam("firstName", firstName)
				.toUriString();

		LOG.info("[RestTemplate] GET {}", url);

		ResponseEntity<List<EmployeeResponse>> response = restTemplate.exchange(
				url,
				HttpMethod.GET,
				null,
				new ParameterizedTypeReference<List<EmployeeResponse>>() {});

		return response.getBody();
	}

	// -----------------------------------------------------------------------
	// GET /api/v1/employees/search/{firstName}  (PathVariable variant)
	// -----------------------------------------------------------------------

	public List<EmployeeResponse> getEmployeesByFirstNamePath(String firstName) {
		String url = baseUrl + "/search/{firstName}";
		LOG.info("[RestTemplate] GET {} (firstName={})", url, firstName);

		ResponseEntity<List<EmployeeResponse>> response = restTemplate.exchange(
				url,
				HttpMethod.GET,
				null,
				new ParameterizedTypeReference<List<EmployeeResponse>>() {},
				firstName);

		return response.getBody();
	}

	// -----------------------------------------------------------------------
	// POST /api/v1/employees
	// -----------------------------------------------------------------------

	/**
	 * Using postForObject() — sends the request body and returns the deserialized
	 * response body. Wraps the body in HttpEntity automatically.
	 */
	public EmployeeResponse createEmployee(EmployeeRequest request) {
		LOG.info("[RestTemplate] POST {}", baseUrl);

		// postForObject(url, request, responseType)
		return restTemplate.postForObject(baseUrl, request, EmployeeResponse.class);
	}

	/**
	 * Alternate: postForEntity() — returns ResponseEntity with status 201 CREATED.
	 */
	public EmployeeResponse createEmployeeWithEntity(EmployeeRequest request) {
		LOG.info("[RestTemplate] POST (entity) {}", baseUrl);

		ResponseEntity<EmployeeResponse> response =
				restTemplate.postForEntity(baseUrl, request, EmployeeResponse.class);

		LOG.info("[RestTemplate] Status: {}", response.getStatusCode()); // 201 CREATED
		return response.getBody();
	}

	// -----------------------------------------------------------------------
	// PUT /api/v1/employees/{id}
	// -----------------------------------------------------------------------

	/**
	 * Using exchange() with HttpMethod.PUT — put() exists but returns void,
	 * so exchange() is better when you need the updated response body.
	 */
	public EmployeeResponse updateEmployee(String id, EmployeeRequest request) {
		String url = baseUrl + "/{id}";
		LOG.info("[RestTemplate] PUT {} (id={})", url, id);

		HttpEntity<EmployeeRequest> httpEntity = new HttpEntity<>(request);

		ResponseEntity<EmployeeResponse> response = restTemplate.exchange(
				url,
				HttpMethod.PUT,
				httpEntity,
				EmployeeResponse.class,
				id);

		LOG.info("[RestTemplate] Status: {}", response.getStatusCode());
		return response.getBody();
	}

	// -----------------------------------------------------------------------
	// DELETE /api/v1/employees/{id}
	// -----------------------------------------------------------------------

	/**
	 * delete() is the simplest option; returns void.
	 * Server responds with 204 NO CONTENT.
	 */
	public void deleteEmployee(String id) {
		String url = baseUrl + "/{id}";
		LOG.info("[RestTemplate] DELETE {} (id={})", url, id);
		restTemplate.delete(url, id);
		LOG.info("[RestTemplate] Employee {} deleted (204 No Content)", id);
	}
}
