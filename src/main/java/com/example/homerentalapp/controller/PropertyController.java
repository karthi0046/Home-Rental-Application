package com.example.homerentalapp.controller;

import com.example.homerentalapp.model.Booking;
import com.example.homerentalapp.model.BookingStatus;
import com.example.homerentalapp.model.LivingStatus;
import java.io.IOException;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.example.homerentalapp.dto.BookingHistoryDTO;
import com.example.homerentalapp.dto.PropertyDTO;
import com.example.homerentalapp.dto.PropertyHistoryDTO;
import com.example.homerentalapp.model.Property;
import com.example.homerentalapp.model.Role;
import com.example.homerentalapp.model.User;
import com.example.homerentalapp.repo.BookingRepo;
import com.example.homerentalapp.repo.PropertyRepo;
import com.example.homerentalapp.repo.UserRepo;
import com.example.homerentalapp.security.util.JwtUtil;
import com.example.homerentalapp.service.BookingUtils;
import com.example.homerentalapp.service.PropertyService;

import jakarta.servlet.http.HttpSession;

@RestController
@CrossOrigin(origins = "http://localhost:5500", allowCredentials = "true")
@RequestMapping("/api/users")
public class PropertyController {

	@Autowired
	PropertyService propertyService;

	@Autowired
	UserRepo userRepo;

	@Autowired
	JwtUtil jwtUtil;

	@Autowired
	PropertyRepo propertyRepo;
	
	@Autowired
	BookingRepo bookingRepo;

	@PostMapping(value = "/owner/addProperties", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	public ResponseEntity<?> addProperties(@RequestPart("property") PropertyDTO propertyDTO,
			@RequestPart("images") List<MultipartFile> images, @RequestHeader("Authorization") String authHeader) {
		if (authHeader == null || !authHeader.startsWith("Bearer ")) {
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Missing or invalid Authorization header.");
		}
		String token = authHeader.substring(7);
		String email = jwtUtil.extractEmail(token);
		Optional<User> optionalUser = userRepo.findByEmail(email);
		if (optionalUser.isEmpty()) {
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid token user.");
		}
		User loggedUser = optionalUser.get();

		if (loggedUser.getRole() != Role.OWNER) {
			return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Only owners can add properties.");
		}
		try {
			Property savedProperty = propertyService.addProperties(propertyDTO, images, loggedUser);
			return ResponseEntity.ok("Your property was added successfully!");
		} catch (IOException e) {
			e.printStackTrace();
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Image upload failed.");
		}
	}

	@GetMapping("/owner/viewOwnerProperties")
	public ResponseEntity<?> viewOwnerProperties(@RequestHeader("Authorization") String authHeader) {

		if (authHeader == null || !authHeader.startsWith("Bearer ")) {
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Missing or invalid Authorization header.");
		}
		String token = authHeader.substring(7);
		String email = jwtUtil.extractEmail(token);

		Optional<User> optionalUser = userRepo.findByEmail(email);
		if (optionalUser.isEmpty()) {
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid token user.");
		}

		User loggedUser = optionalUser.get();
		if (loggedUser.getRole() != Role.OWNER) {
			return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Only owners can add properties.");
		}
		List<Property> properties = propertyService.viewProperties(loggedUser);
		return ResponseEntity.ok(properties);
	}

	@GetMapping("/tenant/searchProperties")
	public ResponseEntity<?> getAllAvailableProperties() {
		List<Property> propertyList = propertyService.getAllAvailableProperties();
		if (propertyList.isEmpty()) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body("No properties found.");
		}
		return ResponseEntity.ok(propertyList);
	}

	@PutMapping("/owner/updatePropertiesAvailablity/{propertyId}/{available}")
	public ResponseEntity<?> updatePropertiesAvailablity(@PathVariable int propertyId,
			@PathVariable boolean available) {
		return propertyService.updatePropertiesAvailablity(propertyId, available);
	}

	@DeleteMapping("/owner/deletePropertyById/{propertyId}")
	public ResponseEntity<?> deletePropertyById(@PathVariable int propertyId) {
		return propertyService.deletePropertyById(propertyId);
	}

	@GetMapping("/owner/viewHistory")
	public ResponseEntity<?> viewPropertyBookingHistory(@RequestHeader("Authorization") String authHeader) {
		if (authHeader == null || !authHeader.startsWith("Bearer ")) {
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Missing or invalid Authorization header.");
		}

		String token = authHeader.substring(7);
		String email = jwtUtil.extractEmail(token);

		Optional<User> optionalUser = userRepo.findByEmail(email);
		if (optionalUser.isEmpty()) {
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid token user.");
		}

		User loggedUser = optionalUser.get();
		List<Property> properties = propertyRepo.findPropertyByUser(loggedUser);
		LocalDate today = LocalDate.now();

		List<PropertyHistoryDTO> response = properties.stream().map(property -> {
			List<BookingHistoryDTO> bookingDTOs = property.getBookings().stream().map(booking -> {
				LocalDate start = booking.getBookingStartDate();
				LocalDate plannedEnd = booking.getBookingEndDate();
				LocalDate actualEnd = booking.getActualEndDate();

				LocalDate end = (actualEnd != null) ? actualEnd : plannedEnd;

				// Determine living status
				
				LivingStatus livingStatus = BookingUtils.calculateLivingStatus(booking);
				long duration = BookingUtils.calculateStayDuration(booking);

//				LivingStatus livingStatus = null;
//				long duration = 0;
//
//				if (booking.getStatus() == BookingStatus.APPROVED) {
//					if (actualEnd != null && actualEnd.isBefore(plannedEnd)) {
//						livingStatus = LivingStatus.LEFT_EARLY;
//						if (start != null && actualEnd != null && !actualEnd.isBefore(start)) {
//							duration = ChronoUnit.DAYS.between(start, actualEnd);
//						}
//					} else if (start != null && end != null && 
//					        (today.isEqual(start) || (today.isAfter(start) && !today.isAfter(end)))) {
//					    // today >= start && today <= end
//					    livingStatus = LivingStatus.CURRENTLY_LIVING;
//					    duration = 0;
//					} else if (end != null && today.isAfter(end)) {
//					    livingStatus = LivingStatus.COMPLETED;
//					    if (start != null && plannedEnd != null && !plannedEnd.isBefore(start)) {
//					        duration = ChronoUnit.DAYS.between(start, plannedEnd);
//					    }
//					}
//				}

				return BookingHistoryDTO.builder().bookingId(booking.getBookingId()).bookerName(booking.getBookerName())
						.phone(booking.getPhone()).status(booking.getStatus()).bookingDate(booking.getBookingDate())
						.bookingStartDate(start).bookingEndDate(plannedEnd).actualEndDate(actualEnd)
						.durationInDays(duration).livingStatus(livingStatus).build();
			}).collect(Collectors.toList());

			return PropertyHistoryDTO.builder().propertyId(property.getId()).title(property.getTitle())
					.address(property.getAddress()).rent(property.getRent()).rooms(property.getRooms())
					.imagePaths(property.getImagePaths()).bookingHistory(bookingDTOs).build();
		}).collect(Collectors.toList());

		return ResponseEntity.ok(response);
	}
	
	
	@GetMapping("/owner/viewSinglePropertyHistory/{propertyId}")
	public ResponseEntity<?> viewSinglePropertyHistory(
	    @PathVariable int propertyId,
	    @RequestHeader("Authorization") String authHeader) {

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

	    Optional<Property> propertyOpt = propertyRepo.findById(propertyId);
	    if (propertyOpt.isEmpty()) {
	        return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Property not found.");
	    }

	    Property property = propertyOpt.get();
	    if (property.getUser().getUserId() != owner.getUserId()) {
	        return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Not your property.");
	    }

	    List<Booking> bookings = bookingRepo.findByProperty(property);
	    List<BookingHistoryDTO> history = bookings.stream().map(booking -> {
	        long duration = BookingUtils.calculateStayDuration(booking);
	        LivingStatus livingStatus = BookingUtils.calculateLivingStatus(booking);
	        return new BookingHistoryDTO(
	            booking.getBookingId(),
	            booking.getBookerName(),
	            booking.getPhone(),
	            booking.getStatus(),
	            booking.getBookingDate(),
	            booking.getBookingStartDate(),
	            booking.getBookingEndDate(),
	            booking.getActualEndDate(),
	            duration,
	            livingStatus
	        );
	    }).toList();

	    return ResponseEntity.ok(history);
	}

	
	


	@GetMapping("/tenant/getPropertyHistorySummary/{propertyId}")
	public ResponseEntity<?> getPropertyHistorySummary(@PathVariable int propertyId) {

		Optional<Property> optionalProperty = propertyRepo.findById(propertyId);

		if (optionalProperty.isEmpty()) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Property not found.");
		}

		Property property = optionalProperty.get();
		List<Booking> bookings = property.getBookings();

		int totalBookings = bookings.size();
		System.out.println("Bookking size : " + totalBookings); // 2

		long totalStayDays = bookings.stream()
				.filter(b -> b.getBookingStartDate() != null && b.getBookingEndDate() != null)
				.mapToLong(b -> ChronoUnit.DAYS.between(b.getBookingStartDate(),
						b.getActualEndDate() != null ? b.getActualEndDate() : b.getBookingEndDate()))
				.sum();

		long avgStay = totalBookings > 0 ? totalStayDays / totalBookings : 0;

		String lastStatus = "No Bookings";
		//  Only consider APPROVED bookings for calculating last living status
		List<Booking> approvedBookings = bookings.stream().filter(b -> b.getStatus() == BookingStatus.APPROVED)
				.filter(b -> b.getBookingStartDate() != null)
				.sorted(Comparator.comparing(Booking::getBookingStartDate).reversed()).toList();

		if (!approvedBookings.isEmpty()) {
			Booking lastBooking = approvedBookings.get(0);
			LivingStatus livingStatus = BookingUtils.calculateLivingStatus(lastBooking);
			lastStatus = livingStatus != null ? livingStatus.name() : "UNKNOWN";
		}

		Map<String, Object> summary = new HashMap<>();
		summary.put("totalBookings", totalBookings);
		summary.put("averageStayDays", avgStay);
		summary.put("lastStatus", lastStatus);
		return ResponseEntity.ok(summary);
	}
}
