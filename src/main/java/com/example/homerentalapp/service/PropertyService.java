package com.example.homerentalapp.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;
import org.springframework.web.multipart.MultipartFile;

import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.example.homerentalapp.dto.PropertyDTO;
import com.example.homerentalapp.model.Property;
import com.example.homerentalapp.model.User;
import com.example.homerentalapp.repo.BookingRepo;
import com.example.homerentalapp.repo.PropertyRepo;
import com.example.homerentalapp.repo.UserRepo;
import com.example.homerentalapp.security.util.JwtUtil;

import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;

@Service
public class PropertyService {

	@Autowired
	PropertyRepo propertyRepo;

	@Autowired
	BookingRepo bookingRepo;

	@Autowired
	JwtUtil jwtUtil;

	@Autowired
	UserRepo userRepo;

	public Property addProperties(PropertyDTO propertyDTO, List<MultipartFile> images, User loggedUser) throws IOException {
		
		String uploadDir = System.getProperty("user.dir") + "/uploads/";
		Files.createDirectories(Paths.get(uploadDir));
		
		List<String> imagePaths = new ArrayList<>();
		
		for (MultipartFile image : images) {	
			String filename = UUID.randomUUID() + "_" + image.getOriginalFilename();
			Path path = Paths.get(uploadDir + filename);
			image.transferTo(path.toFile());
	        imagePaths.add("/uploads/" + filename);
		}
		
		Property property = new Property();
		property.setTitle(propertyDTO.getTitle());
		property.setDescription(propertyDTO.getDescription());
		property.setAddress(propertyDTO.getAddress());
		property.setRent(propertyDTO.getRent());
		property.setRooms(propertyDTO.getRooms());
		property.setAvailable(propertyDTO.getAvailable());
		property.setImagePaths(imagePaths);
		property.setUser(loggedUser);

		return propertyRepo.save(property);
	}

	
	
	public List<Property> viewProperties(User loggedUser) {
		return propertyRepo.findPropertyByUser(loggedUser);
	}

	
	
	public List<Property> getAllAvailableProperties() {
		return propertyRepo.findAll();
	}

	
	
	public ResponseEntity<?> deletePropertyById(int propertyId) {
		Optional<Property> optionalProperty = propertyRepo.findById(propertyId);
		if (optionalProperty.isEmpty()) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Property not found");
		}
		propertyRepo.deletePropertyById(propertyId);
		return ResponseEntity.ok("Property deleted successfully");
	}

	
	
	public ResponseEntity<?> updatePropertiesAvailablity(int propertyId, boolean available) {
		Optional<Property> optionalProperty = propertyRepo.findById(propertyId);
		if (optionalProperty.isEmpty()) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Property not found");
		}
		Property property = optionalProperty.get();
		property.setAvailable(available);
		propertyRepo.save(property);
		return ResponseEntity.ok(property);
	}

}
