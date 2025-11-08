package com.example.homerentalapp.dto;

import com.example.homerentalapp.model.User;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PropertyDTO {
	private String title;
	private String description;
	private String address;
	private double rent;
	private int rooms;
	private boolean available;

	public boolean getAvailable() {
		return available;
	}
}