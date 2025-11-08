package com.example.homerentalapp.dto;

import java.sql.Date;
import java.time.LocalDate;

import com.example.homerentalapp.model.BookingStatus;
import com.example.homerentalapp.model.LivingStatus;
import com.example.homerentalapp.model.Property;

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
public class BookingRequestStatusDTO {
    private int bookingId;
    private String bookerName;
    private long phone;
    private BookingStatus status;
    private Date bookingDate;
    private LocalDate bookingStartDate;
    private LocalDate bookingEndDate;
    private LivingStatus livingStatus;
    private Property property;

}
