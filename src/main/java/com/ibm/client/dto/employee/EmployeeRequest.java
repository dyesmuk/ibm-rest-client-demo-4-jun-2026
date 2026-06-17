package com.ibm.client.dto.employee;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request DTO sent to the Employee REST API for create / update operations.
 * Field names must match what the server-side @Valid EmployeeRequest expects.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EmployeeRequest {

	private String firstName;
	private String lastName;
	private String email;
	private String department;
	private Double salary;
}
