package com.ibm.client.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ibm.client.dto.employee.EmployeeRequest;
import com.ibm.client.dto.employee.EmployeeResponse;
import com.ibm.client.service.EmployeeRestTemplateService;
import com.ibm.client.service.EmployeeWebClientService;

/**
 * This controller acts as a thin proxy / demo layer.
 *
 * Two route prefixes expose both client implementations side-by-side so you
 * can hit them independently via Postman / curl:
 *
 *   /client/rt/**   → delegates to EmployeeRestTemplateService
 *   /client/wc/**   → delegates to EmployeeWebClientService
 *
 * This makes it easy to compare the two approaches during development.
 */
@RestController
@RequestMapping("/client")
public class EmployeeClientController {

	private final EmployeeRestTemplateService rtService;
	private final EmployeeWebClientService    wcService;

	public EmployeeClientController(EmployeeRestTemplateService rtService,
	                                EmployeeWebClientService wcService) {
		this.rtService = rtService;
		this.wcService = wcService;
	}

	// =======================================================================
	// RestTemplate routes  →  /client/rt/**
	// =======================================================================

	@GetMapping("/rt/employees")
	public ResponseEntity<List<EmployeeResponse>> rtGetAll() {
		return ResponseEntity.ok(rtService.getAllEmployees());
	}

	@GetMapping("/rt/employees/{id}")
	public ResponseEntity<EmployeeResponse> rtGetById(@PathVariable String id) {
		return ResponseEntity.ok(rtService.getEmployeeById(id));
	}

	@GetMapping("/rt/employees/email")
	public ResponseEntity<EmployeeResponse> rtGetByEmail(@RequestParam String email) {
		return ResponseEntity.ok(rtService.getEmployeeByEmail(email));
	}

	@GetMapping("/rt/employees/search")
	public ResponseEntity<List<EmployeeResponse>> rtSearchByName(@RequestParam String firstName) {
		return ResponseEntity.ok(rtService.getEmployeesByFirstName(firstName));
	}

	@GetMapping("/rt/employees/search/{firstName}")
	public ResponseEntity<List<EmployeeResponse>> rtSearchByNamePath(@PathVariable String firstName) {
		return ResponseEntity.ok(rtService.getEmployeesByFirstNamePath(firstName));
	}

	@PostMapping("/rt/employees")
	public ResponseEntity<EmployeeResponse> rtCreate(@RequestBody EmployeeRequest request) {
		return ResponseEntity.status(HttpStatus.CREATED).body(rtService.createEmployee(request));
	}

	@PutMapping("/rt/employees/{id}")
	public ResponseEntity<EmployeeResponse> rtUpdate(@PathVariable String id,
	                                                  @RequestBody EmployeeRequest request) {
		return ResponseEntity.ok(rtService.updateEmployee(id, request));
	}

	@DeleteMapping("/rt/employees/{id}")
	public ResponseEntity<Void> rtDelete(@PathVariable String id) {
		rtService.deleteEmployee(id);
		return ResponseEntity.noContent().build();
	}

	// =======================================================================
	// WebClient routes  →  /client/wc/**
	// =======================================================================

	@GetMapping("/wc/employees")
	public ResponseEntity<List<EmployeeResponse>> wcGetAll() {
		return ResponseEntity.ok(wcService.getAllEmployees());
	}

	@GetMapping("/wc/employees/{id}")
	public ResponseEntity<EmployeeResponse> wcGetById(@PathVariable String id) {
		return ResponseEntity.ok(wcService.getEmployeeById(id));
	}

	@GetMapping("/wc/employees/email")
	public ResponseEntity<EmployeeResponse> wcGetByEmail(@RequestParam String email) {
		return ResponseEntity.ok(wcService.getEmployeeByEmail(email));
	}

	@GetMapping("/wc/employees/search")
	public ResponseEntity<List<EmployeeResponse>> wcSearchByName(@RequestParam String firstName) {
		return ResponseEntity.ok(wcService.getEmployeesByFirstName(firstName));
	}

	@GetMapping("/wc/employees/search/{firstName}")
	public ResponseEntity<List<EmployeeResponse>> wcSearchByNamePath(@PathVariable String firstName) {
		return ResponseEntity.ok(wcService.getEmployeesByFirstNamePath(firstName));
	}

	@PostMapping("/wc/employees")
	public ResponseEntity<EmployeeResponse> wcCreate(@RequestBody EmployeeRequest request) {
		return ResponseEntity.status(HttpStatus.CREATED).body(wcService.createEmployee(request));
	}

	@PutMapping("/wc/employees/{id}")
	public ResponseEntity<EmployeeResponse> wcUpdate(@PathVariable String id,
	                                                  @RequestBody EmployeeRequest request) {
		return ResponseEntity.ok(wcService.updateEmployee(id, request));
	}

	@DeleteMapping("/wc/employees/{id}")
	public ResponseEntity<Void> wcDelete(@PathVariable String id) {
		wcService.deleteEmployee(id);
		return ResponseEntity.noContent().build();
	}
}
