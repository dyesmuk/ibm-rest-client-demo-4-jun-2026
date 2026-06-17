package com.ibm.client.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
public class AppConfig {

	@Value("${employee.api.base-url}")
	private String baseUrl;

	/**
	 * RestTemplate — classic, synchronous/blocking HTTP client.
	 * Still widely used in enterprise Spring Boot apps.
	 */
	@Bean
	public RestTemplate restTemplate() {
		return new RestTemplate();
	}

	/**
	 * WebClient — modern, non-blocking/reactive HTTP client introduced in Spring 5.
	 * Preferred for new development; supports both sync and async usage.
	 */
	@Bean
	public WebClient webClient() {
		return WebClient.builder()
				.baseUrl(baseUrl)
				.build();
	}
}
