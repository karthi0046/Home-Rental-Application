package com.example.homerentalapp.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

	@Autowired
	JavaMailSender javaMailSender;

	public void sendOtpEmail(String email, String otp) {
		SimpleMailMessage message = new SimpleMailMessage();
		message.setTo(email);
		message.setSubject("Your OTP for Home Rental App");
		message.setText("Hello,\n\nYour OTP is: " + otp + "\n\nIt is valid for 5 minutes.\n\nThank you!");
		message.setFrom("ramkarthi428@gmail.com");
		javaMailSender.send(message);
	}
	
	
	

}
