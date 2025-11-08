package com.example.homerentalapp.dto;

import java.util.List;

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
public class PropertyHistoryDTO {
    private int propertyId;
    private String title;
    private String address;
    private double rent;
    private int rooms;
    private List<String> imagePaths;
    private List<BookingHistoryDTO> bookingHistory;
}
