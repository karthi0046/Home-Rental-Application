package com.example.homerentalapp.repo;

import java.util.List;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.example.homerentalapp.model.Property;
import com.example.homerentalapp.model.User;

import jakarta.transaction.Transactional;

@Repository
public interface PropertyRepo extends JpaRepository<Property, Integer> {
	
//	@EntityGraph(attributePaths = "bookings")
//	  List<Property> findPropertyByUser(User user);
	
	@Query("SELECT DISTINCT p FROM Property p LEFT JOIN FETCH p.bookings WHERE p.user = :user")
	List<Property> findPropertyByUser(@Param("user") User user);

	  
	  @Modifying
	  @Transactional
	  @Query("DELETE FROM Property p WHERE p.id = :propertyId")
	  void deletePropertyById(@Param("propertyId") int propertyId);

	
}
