package com.example.homerentalapp.model;

import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.CascadeType;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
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
public class Property {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "property_id")
	private int id;
	private String title;
	private String description;
	private String address;
	private double rent;
	private int rooms;
	private boolean available;
	
	
	@ElementCollection
	@CollectionTable(name = "property_images", joinColumns = @JoinColumn(name = "property_id"))
	@Column(name = "image_path")
	private List<String> imagePaths = new ArrayList<>();

	@ManyToOne
	@JoinColumn(name = "user_id") // Foreign key in property table
	private User user;
	
	@OneToMany(mappedBy = "property", cascade = CascadeType.ALL, orphanRemoval = true)
	@JsonIgnore
	private List<Booking> bookings = new ArrayList<>();

	public boolean getAvailable() {
		return available;
	}

	public void setAvailable(boolean available) {
		this.available = available;
	}

	@Override
	public String toString() {
		return "Property [id=" + id + ", title=" + title + ", description=" + description + ", address=" + address
				+ ", rent=" + rent + ", rooms=" + rooms + ", available=" + available + ", imagePaths=" + imagePaths
				+ ", user=" + user + ", bookings=" + bookings + "]";
	}
}
