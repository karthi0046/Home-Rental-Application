package com.example.homerentalapp.controller;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.apache.catalina.connector.Response;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.homerentalapp.dto.BookingHistoryDTO;
import com.example.homerentalapp.dto.BookingRequestDTO;
import com.example.homerentalapp.dto.UpdateBookingStatusDTO;
import com.example.homerentalapp.model.Booking;
import com.example.homerentalapp.model.BookingStatus;
import com.example.homerentalapp.model.LivingStatus;
import com.example.homerentalapp.model.Property;
import com.example.homerentalapp.model.Role;
import com.example.homerentalapp.model.User;
import com.example.homerentalapp.repo.BookingRepo;
import com.example.homerentalapp.repo.PropertyRepo;
import com.example.homerentalapp.repo.UserRepo;
import com.example.homerentalapp.security.util.JwtUtil;
import com.example.homerentalapp.service.BookingService;
import com.example.homerentalapp.service.BookingUtils;

import jakarta.servlet.http.HttpSession;

@RestController
@CrossOrigin(origins = "http://localhost:5500", allowCredentials = "true")
@RequestMapping("/api/users")
public class BookingController {

	@Autowired
	BookingService bookingService;

	@Autowired
	BookingRepo bookingRepo;

	@Autowired
	JavaMailSender javaMailSender;

	@Autowired
	UserRepo userRepo;

	@PostMapping("/tenant/bookProperty/{propertyId}")
	public ResponseEntity<?> bookProperty(@PathVariable int propertyId, @RequestBody BookingRequestDTO dto,
			@RequestHeader("Authorization") String authHeader) {
		return bookingService.bookProperty(propertyId, dto, authHeader);
	}

	@GetMapping("/tenant/viewBookings")
	public ResponseEntity<?> viewBookings(@RequestHeader("Authorization") String authHeader) {
		return bookingService.viewBookings(authHeader);
	}

	@GetMapping("/owner/viewBookingRequest")
	public ResponseEntity<?> viewBookingRequest(@RequestHeader("Authorization") String authHeader) {
		return bookingService.viewBookingRequest(authHeader);
	}

	@PutMapping("/owner/updateBookingStatus/{bookingId}/status")
	public ResponseEntity<?> updateBookingStatus(@PathVariable int bookingId,
			@RequestBody UpdateBookingStatusDTO bookingStatusDTO) {

		Optional<Booking> bookingOptional = bookingRepo.findById(bookingId);
		if (bookingOptional.isEmpty()) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Booking not found");
		}
		Booking booking = bookingOptional.get();
		// ✅ Only apply restriction when approving
		if (bookingStatusDTO.getStatus() == BookingStatus.APPROVED) {
			Property property = booking.getProperty();
			LocalDate today = LocalDate.now();

			List<Booking> approvedBookings = bookingRepo.findByPropertyAndStatus(property, BookingStatus.APPROVED);

			boolean conflict = approvedBookings.stream().anyMatch(b -> {
				if (b.getUserId() == booking.getUserId())
					return false; // skip same booking

				LocalDate start = b.getBookingStartDate();
				LocalDate end = b.getActualEndDate() != null ? b.getActualEndDate() : b.getBookingEndDate();

				return (start != null && end != null && !today.isAfter(end) && !today.isBefore(start));
			});

			if (conflict) {
				return ResponseEntity.status(HttpStatus.BAD_REQUEST)
						.body("Another tenant is already approved and currently living in this property.");
			}
		}

		BookingStatus newStatus = bookingStatusDTO.getStatus();

		booking.setStatus(bookingStatusDTO.getStatus());
		bookingRepo.save(booking);

		System.out.println("Booking UserID :" + booking.getUserId());
		Optional<User> optionalUser = userRepo.findById(booking.getUserId());
		if (optionalUser.isEmpty()) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body("User not found");
		}
		User user = optionalUser.get();
		String email = user.getEmail();
		String tenantName = user.getName();
		String propertyTitle = booking.getProperty().getTitle();

		String subject = "Booking Status Update";
		String body;

		if (newStatus == BookingStatus.APPROVED) {
			subject = "🏠 Your Booking is Approved!";
			body = "Dear " + tenantName + ",\n\n" + "Good news! Your booking request for the property \""
					+ propertyTitle + "\" has been APPROVED.\n\n"
					+ "Thank you for using our platform.\n\nRegards,\nHome Rental Team";
		} else if (newStatus == BookingStatus.REJECTED) {
			subject = "🚫 Booking Rejected";
			body = "Dear " + tenantName + ",\n\n" + "Unfortunately, your booking request for the property \""
					+ propertyTitle + "\" has been REJECTED.\n\n"
					+ "Feel free to explore other properties.\n\nRegards,\nHome Rental Team";
		} else {
			body = "Hello " + tenantName + ",\n\nYour booking status has been updated to: " + newStatus.name();
		}

		SimpleMailMessage message = new SimpleMailMessage();
		message.setTo(email);
		message.setSubject(subject);
		message.setText(body);
		message.setFrom("ramkarthick.selvam@digient.in");
		javaMailSender.send(message);
		
		 return ResponseEntity.ok("Status updated and notification sent.");
	}

	@DeleteMapping("/owner/deleteBookingRequests/{bookingId}")
	public ResponseEntity<?> deleteBookingRequests(@PathVariable int bookingId) {
		bookingService.deleteBookingRequests(bookingId);
		return ResponseEntity.ok("Booking deleted successfully");
	}

	@DeleteMapping("/tenant/cancelBookingRequests/{bookingId}")
	public ResponseEntity<?> cancelBookingRequests(@PathVariable int bookingId) {
		boolean cancelledBooking = bookingService.cancelBookingRequests(bookingId);

		if (cancelledBooking) {
			return ResponseEntity.ok("Booking cancelled successfully.");
		} else {
			return ResponseEntity.badRequest().body("Cannot cancel booking.");
		}
	}

	@PutMapping("/owner/markLeftEarly/{bookingId}")
	public ResponseEntity<?> markTenantLeftEarly(@PathVariable int bookingId) {
		return bookingService.markTenantLeftEarly(bookingId);
	}

	
//	@GetMapping("/owner/viewSinglePropertyHistory/{propertyId}")
//	public ResponseEntity<?> viewSinglePropertyHistory(
//	    @PathVariable int propertyId) {
//
//	 return bookingService.viewSinglePropertyHistory(propertyId);
//	}
	
	

}
