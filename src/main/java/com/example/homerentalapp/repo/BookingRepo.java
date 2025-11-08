package com.example.homerentalapp.repo;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.example.homerentalapp.model.Booking;
import com.example.homerentalapp.model.BookingStatus;
import com.example.homerentalapp.model.Property;

import jakarta.transaction.Transactional;


@Repository
public interface BookingRepo  extends JpaRepository<Booking, Integer>{

	@Query("SELECT b FROM Booking b WHERE b.property.user.userId = :ownerId")
	List<Booking> findAllBookingsByUserId(@Param("ownerId") int ownerId);


	 boolean existsByUserIdAndProperty_IdAndStatusIn
	 (int userId, int propertyId, List<BookingStatus> statuses);

	 
	 List<Booking> findByUserId(int userId);
	 
	 List<Booking> findByPropertyAndStatus(Property property, BookingStatus status);

	 // for view History of propery
	 List<Booking> findByProperty(Property property);
	  	 
}
