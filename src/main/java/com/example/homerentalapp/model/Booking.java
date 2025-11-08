package com.example.homerentalapp.model;

import java.sql.Date;
import java.time.LocalDate;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Booking {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private int bookingId;
	private int userId;
	private String bookerName;
	@Enumerated(EnumType.STRING)
	private BookingStatus status;
	private long phone;
	private Date bookingDate;
	
	// ✅ New fields to capture planned stay
	private LocalDate bookingStartDate; // Start of stay
	private LocalDate bookingEndDate; // End of stay (planned)

	// ✅ Optional: Only set if tenant leaves early
	private LocalDate actualEndDate;

	@ManyToOne
	@JoinColumn(name = "property_id", nullable = true)
	private Property property;

}
