package com.ibm.client;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import com.ibm.client.dto.employee.EmployeeRequest;
import com.ibm.client.dto.employee.EmployeeResponse;
import com.ibm.client.service.EmployeeRestTemplateService;
import com.ibm.client.service.EmployeeWebClientService;

/**
 * CommandLineRunner that exercises the Employee REST API on application startup.
 *
 * Demonstrates the full CRUD cycle using both RestTemplate and WebClient.
 * Comment out either block if the server is not running.
 */
@Component
public class EmployeeClientRunner implements CommandLineRunner {

	private static final Logger LOG = LoggerFactory.getLogger(EmployeeClientRunner.class);

	private final EmployeeRestTemplateService rtService;
	private final EmployeeWebClientService    wcService;

	public EmployeeClientRunner(EmployeeRestTemplateService rtService,
	                            EmployeeWebClientService wcService) {
		this.rtService = rtService;
		this.wcService = wcService;
	}

	@Override
	public void run(String... args) throws Exception {

		LOG.info("=============================================================");
		LOG.info("  Employee REST Client Demo — startup runner");
		LOG.info("=============================================================");

		// ------------------------------------------------------------------
		// 1. RestTemplate demo
		// ------------------------------------------------------------------
		LOG.info("\n--- RestTemplate: getAllEmployees ---");
		try {
			List<EmployeeResponse> all = rtService.getAllEmployees();
			all.forEach(e -> LOG.info("  {}", e));

			if (!all.isEmpty()) {
				String firstId = all.get(0).getId();

				LOG.info("\n--- RestTemplate: getEmployeeById ({}) ---", firstId);
				EmployeeResponse byId = rtService.getEmployeeById(firstId);
				LOG.info("  {}", byId);

				LOG.info("\n--- RestTemplate: getEmployeeByEmail ({}) ---", byId.getEmail());
				EmployeeResponse byEmail = rtService.getEmployeeByEmail(byId.getEmail());
				LOG.info("  {}", byEmail);

				LOG.info("\n--- RestTemplate: searchByFirstName ({}) ---", byId.getFirstName());
				List<EmployeeResponse> byName = rtService.getEmployeesByFirstName(byId.getFirstName());
				byName.forEach(e -> LOG.info("  {}", e));
			}

			LOG.info("\n--- RestTemplate: createEmployee ---");
			EmployeeRequest newEmployee = EmployeeRequest.builder()
					.firstName("Sonu")
					.lastName("Reddy")
					.email("sonu.reddy@ibm.com")
					.department("Engineering")
					.salary(75000.0)
					.build();
			EmployeeResponse created = rtService.createEmployee(newEmployee);
			LOG.info("  Created: {}", created);

			LOG.info("\n--- RestTemplate: updateEmployee ({}) ---", created.getId());
			EmployeeRequest updated = EmployeeRequest.builder()
					.firstName("Sonu")
					.lastName("Reddy")
					.email("sonu.reddy@ibm.com")
					.department("Architecture")
					.salary(90000.0)
					.build();
			EmployeeResponse updatedResp = rtService.updateEmployee(created.getId(), updated);
			LOG.info("  Updated: {}", updatedResp);

			LOG.info("\n--- RestTemplate: deleteEmployee ({}) ---", created.getId());
			rtService.deleteEmployee(created.getId());
			LOG.info("  Deleted successfully.");

		} catch (Exception e) {
			LOG.warn("[RestTemplate] Server may not be running: {}", e.getMessage());
		}

		// ------------------------------------------------------------------
		// 2. WebClient demo
		// ------------------------------------------------------------------
		LOG.info("\n--- WebClient: getAllEmployees ---");
		try {
			List<EmployeeResponse> all = wcService.getAllEmployees();
			all.forEach(e -> LOG.info("  {}", e));

			if (!all.isEmpty()) {
				String firstId = all.get(0).getId();

				LOG.info("\n--- WebClient: getEmployeeById ({}) ---", firstId);
				EmployeeResponse byId = wcService.getEmployeeById(firstId);
				LOG.info("  {}", byId);

				LOG.info("\n--- WebClient: getEmployeeByEmail ({}) ---", byId.getEmail());
				EmployeeResponse byEmail = wcService.getEmployeeByEmail(byId.getEmail());
				LOG.info("  {}", byEmail);

				LOG.info("\n--- WebClient: searchByFirstName ({}) ---", byId.getFirstName());
				List<EmployeeResponse> byName = wcService.getEmployeesByFirstName(byId.getFirstName());
				byName.forEach(e -> LOG.info("  {}", e));
			}

			LOG.info("\n--- WebClient: createEmployee ---");
			EmployeeRequest newEmployee = EmployeeRequest.builder()
					.firstName("Monu")
					.lastName("Rao")
					.email("monu.rao@ibm.com")
					.department("Product")
					.salary(80000.0)
					.build();
			EmployeeResponse created = wcService.createEmployee(newEmployee);
			LOG.info("  Created: {}", created);

			LOG.info("\n--- WebClient: updateEmployee ({}) ---", created.getId());
			EmployeeRequest updated = EmployeeRequest.builder()
					.firstName("Monu")
					.lastName("Rao")
					.email("monu.rao@ibm.com")
					.department("CTO Office")
					.salary(95000.0)
					.build();
			EmployeeResponse updatedResp = wcService.updateEmployee(created.getId(), updated);
			LOG.info("  Updated: {}", updatedResp);

			LOG.info("\n--- WebClient: deleteEmployee ({}) ---", created.getId());
			wcService.deleteEmployee(created.getId());
			LOG.info("  Deleted successfully.");

		} catch (Exception e) {
			LOG.warn("[WebClient] Server may not be running: {}", e.getMessage());
		}

		LOG.info("\n=============================================================");
		LOG.info("  Runner complete. Hit http://localhost:8095/client/rt|wc/**");
		LOG.info("=============================================================");
	}
}
