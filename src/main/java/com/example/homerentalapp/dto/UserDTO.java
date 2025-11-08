package com.example.homerentalapp.dto;

import com.example.homerentalapp.model.Role;
import com.example.homerentalapp.model.User;

import lombok.AllArgsConstructor;
import lombok.Builder;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;


@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserDTO {

	private String name;
	private String email;
	private String password;
	private Role role;
	private long phone;

}