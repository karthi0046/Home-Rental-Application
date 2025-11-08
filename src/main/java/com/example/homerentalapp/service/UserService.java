package com.example.homerentalapp.service;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.example.homerentalapp.dto.NewPasswordDTO;
import com.example.homerentalapp.dto.UserDTO;
import com.example.homerentalapp.model.User;
import com.example.homerentalapp.repo.UserRepo;
import com.example.homerentalapp.security.util.JwtUtil;

@Service
public class UserService {

	@Autowired
	UserRepo userRepo;

	@Autowired
	private PasswordEncoder passwordEncoder;

	@Autowired
	private JwtUtil jwtUtil;

	public User registerUser(UserDTO userdto) {
																																																																																																																																																																																																																																																																																																																																																																	
		if (userRepo.findByEmail(userdto.getEmail()).isPresent()) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already in use");
		}

		User user = User.builder().name(userdto.getName()).email(userdto.getEmail())
				.password(passwordEncoder.encode(userdto.getPassword())).role(userdto.getRole())
				.phone(userdto.getPhone()).build();
		
		return userRepo.save(user);
	}

	
	public Map<String, Object> userLogin(String email, String rawPassword) {
		
		Optional<User> optionalUser = userRepo.findByEmail(email);
		if (optionalUser.isEmpty()) {
			throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid credentials");
		}

		User user = optionalUser.get();

		if (!passwordEncoder.matches(rawPassword, user.getPassword())) {
			throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid credentials");
		}

		String token = jwtUtil.generateToken(user);

		Map<String, Object> response = new HashMap<String, Object>();
		response.put("token", token);
		response.put("userId", user.getUserId());
		response.put("name", user.getName());
		response.put("email", user.getEmail());
		response.put("role", user.getRole());

		return response;
	}

	public ResponseEntity<?> forgotPassword(NewPasswordDTO newPasswordDTO) {
		Optional<User> optionalUser = userRepo.findByEmail(newPasswordDTO.getEmail());
		if (optionalUser.isEmpty()) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body("User not found");
		}
		User user = optionalUser.get();
		user.setPassword(passwordEncoder.encode(newPasswordDTO.getNewpassword()));
		userRepo.save(user);
		return ResponseEntity.ok("Password updated successfully");
	}
	
}
