package com.example.homerentalapp.dto;

import java.sql.Date;
import java.time.LocalDate;

import com.example.homerentalapp.model.BookingStatus;
import com.example.homerentalapp.model.LivingStatus;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class BookingHistoryDTO {
	
	private int bookingId; // ✅ Add this field
	private String bookerName;
    private long phone;
    private BookingStatus status;
    private Date bookingDate;              // when the booking request was made
    private LocalDate bookingStartDate;    // planned move-in
    private LocalDate bookingEndDate;      // planned move-out
    private LocalDate actualEndDate;       // if tenant left/completed early
    private long durationInDays;  // stay duration in days
    private LivingStatus livingStatus;

}
