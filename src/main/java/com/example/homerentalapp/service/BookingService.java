package com.example.homerentalapp.service;

import java.sql.Date;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.hibernate.annotations.TenantId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;

import com.example.homerentalapp.dto.BookingRequestDTO;
import com.example.homerentalapp.dto.BookingRequestStatusDTO;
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

@Service
public class BookingService {

	@Autowired
	BookingRepo bookingRepo;

	@Autowired
	PropertyRepo propertyRepo;

	@Autowired
	UserRepo userRepo;

	@Autowired
	JwtUtil jwtUtil;

	// bookProperty
	public ResponseEntity<?> bookProperty(int propertyId, BookingRequestDTO dto, String authHeader) {
		String token = authHeader.substring(7);
		String email = jwtUtil.extractEmail(token);
		Optional<User> optionalUser = userRepo.findByEmail(email);
		if (optionalUser.isEmpty()) {
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid token.");
		}
		User tenant = optionalUser.get();
		if (tenant.getRole() != Role.TENANT) {
			return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Only tenants can book properties.");
		}
		Optional<Property> propertyOptional = propertyRepo.findById(propertyId);
		if (propertyOptional.isEmpty()) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Property not found.");
		}
		Property property = propertyOptional.get();
		if (!property.getAvailable()) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Property not available.");
		}
		// ✅ Check if a booking already exists for this user & property
		boolean alreadyBooked = bookingRepo.existsByUserIdAndProperty_IdAndStatusIn(tenant.getUserId(), propertyId,
				List.of(BookingStatus.PENDING, BookingStatus.APPROVED));
		if (alreadyBooked) {
			return ResponseEntity.status(HttpStatus.CONFLICT)
					.body("You have already sent a booking request for this property.");
		}

		LocalDate start = dto.getStartDate();
		LocalDate end = dto.getEndDate();
		LocalDate today = LocalDate.now();

		if (start == null || end == null || end.isBefore(start)) {
			return ResponseEntity.badRequest().body("Start and end date must be valid.");
		}

		// ✅ Must be today or future
		if (start.isBefore(today)) {
			return ResponseEntity.badRequest().body("Start date cannot be in the past.");
		}

		// ✅ Only allow bookings starting within next 30 days
		if (start.isAfter(today.plusDays(30))) {
			return ResponseEntity.badRequest().body("Start date must be within the next 30 days.");
		}

		Booking booking = new Booking();
		booking.setBookerName(tenant.getName());
		booking.setPhone(tenant.getPhone());
		booking.setStatus(BookingStatus.PENDING);
		booking.setBookingDate(new Date(System.currentTimeMillis()));
		System.out.println(tenant.getUserId());
		booking.setUserId(tenant.getUserId());
		booking.setBookingStartDate(start);
		booking.setBookingEndDate(end);
		booking.setProperty(property);
		bookingRepo.save(booking);
		return ResponseEntity.ok("Booking request sent!");
	}

	// viewBookings
	public ResponseEntity<?> viewBookings(String authHeader) {
		if (authHeader == null || !authHeader.startsWith("Bearer ")) {
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Missing or invalid Authorization header.");
		}
		String token = authHeader.substring(7);
		String email = jwtUtil.extractEmail(token);
		Optional<User> optionalUser = userRepo.findByEmail(email);
		if (optionalUser.isEmpty()) {
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid token.");
		}
		User tenat = optionalUser.get();
		List<Booking> bookings = bookingRepo.findByUserId(tenat.getUserId());
		return ResponseEntity.ok(bookings);
	}

	// viewBookingRequest
//	public ResponseEntity<?> viewBookingRequest(String authHeader) {
//		if (authHeader == null || !authHeader.startsWith("Bearer ")) {
//			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Missing or invalid Authorization header.");
//		}
//
//		String token = authHeader.substring(7);
//		String email = jwtUtil.extractEmail(token);
//
//		Optional<User> optionalUser = userRepo.findByEmail(email);
//
//		if (optionalUser.isEmpty()) {
//			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid token.");
//		}
//		User owner = optionalUser.get();
//
//		// Fetch bookings for properties owned by this user
//		List<Booking> bookings = bookingRepo.findAllBookingsByUserId(owner.getUserId());
//		 return ResponseEntity.ok(bookings);
//	}
	@GetMapping("/owner/viewBookingRequest")
	public ResponseEntity<?> viewBookingRequest(@RequestHeader("Authorization") String authHeader) {
		if (authHeader == null || !authHeader.startsWith("Bearer ")) {
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Missing or invalid Authorization header.");
		}

		String token = authHeader.substring(7);
		String email = jwtUtil.extractEmail(token);

		Optional<User> optionalUser = userRepo.findByEmail(email);
		if (optionalUser.isEmpty()) {
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid token.");
		}

		User owner = optionalUser.get();
		List<Booking> bookings = bookingRepo.findAllBookingsByUserId(owner.getUserId());

		List<BookingRequestStatusDTO> responses = bookings.stream().map(booking -> {
			LivingStatus status = BookingUtils.calculateLivingStatus(booking);

			return BookingRequestStatusDTO.builder().bookingId(booking.getBookingId())
					.bookerName(booking.getBookerName()).phone(booking.getPhone()).status(booking.getStatus())
					.bookingDate(booking.getBookingDate()).bookingStartDate(booking.getBookingStartDate())
					.bookingEndDate(booking.getBookingEndDate()).livingStatus(status).property(booking.getProperty())
					.build();
		}).collect(Collectors.toList());

		return ResponseEntity.ok(responses);
	}

	// deleteBookingRequests
	public void deleteBookingRequests(int bookingId) {
		bookingRepo.deleteById(bookingId);
	}

	public boolean cancelBookingRequests(int bookingId) {

		Optional<Booking> optionalBooking = bookingRepo.findById(bookingId);
		if (!optionalBooking.isPresent()) {
			return false;
		}
		Booking booking = optionalBooking.get();

		if (booking.getStatus().equals(BookingStatus.PENDING)) {
			bookingRepo.delete(booking);
			return true;
		}
		return false;

	}

	public ResponseEntity<?> markTenantLeftEarly(int bookingId) {
		Optional<Booking> optionalBooking = bookingRepo.findById(bookingId);
		if (optionalBooking.isEmpty()) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Booking not found.");
		}
		Booking booking = optionalBooking.get();
		if (booking.getActualEndDate() != null) {
			return ResponseEntity.badRequest().body("This booking has already ended.");
		}
		LocalDate today = LocalDate.now();
		if (today.isBefore(booking.getBookingStartDate())) {
			return ResponseEntity.badRequest().body("Tenant has not even started staying yet.");
		}
		booking.setActualEndDate(today);
		bookingRepo.save(booking);
		return ResponseEntity.ok("Tenant marked as LEFT_EARLY.");
	}

	
	
//	public ResponseEntity<?> viewSinglePropertyHistory(int propertyId) {
//		Optional<Property> propertyOpt = propertyRepo.findById(propertyId);
//		if (propertyOpt.isEmpty()) {
//			return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Property not found.");
//		}
//		Property property = propertyOpt.get();
//		List<Booking> bookings = bookingRepo.findByProperty(property);
//		if (bookings.isEmpty()) {
//			return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Booking not found.");
//		}
//		return ResponseEntity.ok(bookings);
//	}

}
