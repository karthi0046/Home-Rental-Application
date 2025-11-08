package com.example.homerentalapp.controller;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Random;

import org.apache.catalina.connector.Response;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.example.homerentalapp.dto.LoginDTO;
import com.example.homerentalapp.dto.NewPasswordDTO;
import com.example.homerentalapp.dto.UserDTO;
import com.example.homerentalapp.model.Role;
import com.example.homerentalapp.model.User;
import com.example.homerentalapp.repo.UserRepo;
import com.example.homerentalapp.service.UserService;

import jakarta.servlet.http.HttpSession;

@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = "http://localhost:5500", allowCredentials = "true")
public class UserController {

	@Autowired
	UserService userService;

	@Autowired
	UserRepo userRepo;

	@PostMapping("/register")
	public ResponseEntity<?> registerUser(@RequestBody UserDTO userdto) {

		try {
			User savedUser = userService.registerUser(userdto);
			if (savedUser == null) {
				return ResponseEntity.status(HttpStatus.CONFLICT).body("Email already registered.");
			}
			return ResponseEntity.ok("User registered successfully.");
		} catch (Exception e) {

			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
					.body("Something went wrong during registration. Please try again.");
		}
	}

	@PostMapping("/login")
	public ResponseEntity<?> userLogin(@RequestBody LoginDTO logindata) {

		try {

			Map<String, Object> response = userService.userLogin(logindata.getEmail(), logindata.getPassword());

			if (response == null) {
				return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid email or password.");
			}

			Role role = Role.valueOf(response.get("role").toString());

			// 🔐 Redirect based on ENUM Role
			if (role == Role.TENANT) {
				response.put("redirectUrl", "tenantHome.html");
			} else if (role == Role.OWNER) {
				response.put("redirectUrl", "ownerHome.html");
			}
			return ResponseEntity.ok(response);

		} catch (ResponseStatusException ex) {
			// Known exceptions: Invalid credentials
			return ResponseEntity.status(ex.getStatusCode()).body(ex.getReason());

		} catch (Exception e) {

			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
					.body("Something went wrong during registration. Please try again.");
		}
	}
	
	
}
