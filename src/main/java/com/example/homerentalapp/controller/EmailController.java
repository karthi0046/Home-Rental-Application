package com.example.homerentalapp.controller;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.Optional;
import java.util.Random;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.homerentalapp.dto.NewPasswordDTO;
import com.example.homerentalapp.model.User;
import com.example.homerentalapp.repo.UserRepo;
import com.example.homerentalapp.service.EmailService;

@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = "http://localhost:5500", allowCredentials = "true")
public class EmailController {

	@Autowired
	UserRepo userRepo;

	@Autowired
	EmailService emailService;

	@Autowired
	PasswordEncoder passwordEncoder;

	@PostMapping("/forgotPassword/sendOtp")
	public ResponseEntity<?> sendOtp(@RequestBody Map<String, String> requestemail) {
		String email = requestemail.get("email");
		Optional<User> optionalUser = userRepo.findByEmail(email);
		if (optionalUser.isEmpty()) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body("email must be registerd");
		}
		String otp = String.format("%06d", new Random().nextInt(999999));
		User user = optionalUser.get();
		user.setOtp(otp);
		user.setOtpGeneratedTime(LocalDateTime.now());
		userRepo.save(user);
		emailService.sendOtpEmail(email, otp);

		return ResponseEntity.ok("OTP sent to your email.");
	}

	
	
	@PostMapping("/forgotPassword/verifyOtp")
	public ResponseEntity<?> verifyOtp(@RequestBody Map<String, String> request) {
		String email = request.get("email");
		String otp = request.get("otp");
		
		Optional<User> optionalUser = userRepo.findByEmail(email);
		if (optionalUser.isEmpty()) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body("email must be registerd");
		}
		User user = optionalUser.get();
		if (user.getOtp() != null && !user.getOtp().equals(otp)) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(" Invalid OTP.");
		}
		if (user.getOtpGeneratedTime() != null
				&& Duration.between(user.getOtpGeneratedTime(), LocalDateTime.now()).toMinutes() > 1) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("OTP has expired.");
		}
		return ResponseEntity.ok("OTP verified successfully. You can now reset your password.");
	}

	
	
	@PostMapping("/forgotPassword/reset")
	public ResponseEntity<?> reset(@RequestBody NewPasswordDTO newPasswordDTO) {

		String email = newPasswordDTO.getEmail();
		String newPassword = newPasswordDTO.getNewpassword();

		Optional<User> optionalUser = userRepo.findByEmail(email);
		if (optionalUser.isEmpty()) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body("email must be registerd");
		}
		User user = optionalUser.get();
		user.setPassword(passwordEncoder.encode(newPassword));
		user.setOtp(null);
		user.setOtpGeneratedTime(null);
		userRepo.save(user);
		return ResponseEntity.ok("Password reset successful. Please login with your new password.");
	}
	
}


