package com.ibm.client.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.*;
import static org.springframework.test.web.client.response.MockRestResponseCreators.*;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.client.RestClientTest;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestTemplate;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ibm.client.dto.employee.EmployeeRequest;
import com.ibm.client.dto.employee.EmployeeResponse;

/**
 * Unit test for EmployeeRestTemplateService.
 *
 * MockRestServiceServer intercepts RestTemplate calls and returns canned
 * responses — no actual HTTP traffic, no running server required.
 */
@RestClientTest(components = {EmployeeRestTemplateService.class})
class EmployeeRestTemplateServiceTest {

	@Autowired
	private MockRestServiceServer mockServer;

	@Autowired
	private RestTemplate restTemplate;

	@Autowired
	private ObjectMapper objectMapper;

	private EmployeeRestTemplateService service;

	private static final String BASE_URL = "http://localhost:8080/api/v1/employees";

	@BeforeEach
	void setUp() {
		service = new EmployeeRestTemplateService(restTemplate);
		// inject the base URL the same way @Value would in the real app
		org.springframework.test.util.ReflectionTestUtils.setField(service, "baseUrl", BASE_URL);
	}

	@Test
	void getAllEmployees_shouldReturnList() throws Exception {
		List<EmployeeResponse> employees = List.of(
				EmployeeResponse.builder().id("1").firstName("Alice").email("alice@ibm.com").build(),
				EmployeeResponse.builder().id("2").firstName("Bob").email("bob@ibm.com").build()
		);

		mockServer.expect(requestTo(BASE_URL))
				.andExpect(method(HttpMethod.GET))
				.andRespond(withSuccess(objectMapper.writeValueAsString(employees),
						MediaType.APPLICATION_JSON));

		List<EmployeeResponse> result = service.getAllEmployees();

		assertThat(result).hasSize(2);
		assertThat(result.get(0).getFirstName()).isEqualTo("Alice");
	}

	@Test
	void getEmployeeById_shouldReturnEmployee() throws Exception {
		EmployeeResponse employee =
				EmployeeResponse.builder().id("42").firstName("Carol").email("carol@ibm.com").build();

		mockServer.expect(requestTo(BASE_URL + "/42"))
				.andExpect(method(HttpMethod.GET))
				.andRespond(withSuccess(objectMapper.writeValueAsString(employee),
						MediaType.APPLICATION_JSON));

		EmployeeResponse result = service.getEmployeeById("42");

		assertThat(result.getId()).isEqualTo("42");
		assertThat(result.getFirstName()).isEqualTo("Carol");
	}

	@Test
	void createEmployee_shouldReturnCreatedEmployee() throws Exception {
		EmployeeRequest request = EmployeeRequest.builder()
				.firstName("Dave").lastName("Jones").email("dave@ibm.com")
				.department("HR").salary(60000.0).build();

		EmployeeResponse created = EmployeeResponse.builder()
				.id("99").firstName("Dave").email("dave@ibm.com").build();

		mockServer.expect(requestTo(BASE_URL))
				.andExpect(method(HttpMethod.POST))
				.andRespond(withSuccess(objectMapper.writeValueAsString(created),
						MediaType.APPLICATION_JSON));

		EmployeeResponse result = service.createEmployee(request);

		assertThat(result.getId()).isEqualTo("99");
		assertThat(result.getFirstName()).isEqualTo("Dave");
	}

	@Test
	void deleteEmployee_shouldComplete() {
		mockServer.expect(requestTo(BASE_URL + "/10"))
				.andExpect(method(HttpMethod.DELETE))
				.andRespond(withNoContent());

		service.deleteEmployee("10"); // should not throw
	}
}
