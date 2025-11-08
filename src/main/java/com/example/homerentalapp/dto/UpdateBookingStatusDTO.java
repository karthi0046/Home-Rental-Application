package com.example.homerentalapp.dto;

import com.example.homerentalapp.model.BookingStatus;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class UpdateBookingStatusDTO {
	private BookingStatus status;
}
