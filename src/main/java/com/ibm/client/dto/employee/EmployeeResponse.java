package com.ibm.client.dto.employee;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Response DTO received from the Employee REST API.
 * Field names must match the JSON keys returned by the server.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EmployeeResponse {

	private String id;
	private String firstName;
	private String lastName;
	private String email;
	private String department;
	private Double salary;
}
