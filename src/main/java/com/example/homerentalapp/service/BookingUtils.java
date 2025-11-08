package com.example.homerentalapp.service;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

import com.example.homerentalapp.model.Booking;
import com.example.homerentalapp.model.BookingStatus;
import com.example.homerentalapp.model.LivingStatus;


public class BookingUtils {

	
	public static LivingStatus calculateLivingStatus(Booking booking) {
	    if (booking == null || booking.getStatus() != BookingStatus.APPROVED) {
	        return null;
	    }

	    LocalDate start = booking.getBookingStartDate();
	    LocalDate plannedEnd = booking.getBookingEndDate();
	    LocalDate actualEnd = booking.getActualEndDate();
	    LocalDate today = LocalDate.now();

	    if (start == null || plannedEnd == null) return null;

	    // LEFT_EARLY
	    if (actualEnd != null && actualEnd.isBefore(plannedEnd)) {
	        return LivingStatus.LEFT_EARLY;
	    }

	    // CURRENTLY_LIVING — match your working inline logic
	    LocalDate end = (actualEnd != null) ? actualEnd : plannedEnd;
	    if (start != null && end != null &&
	        (today.isEqual(start) || (today.isAfter(start) && !today.isAfter(end)))) {
	        return LivingStatus.CURRENTLY_LIVING;
	    }

	    // COMPLETED
	    if (actualEnd == null && today.isAfter(plannedEnd)) {
	        return LivingStatus.COMPLETED;
	    }

	    // Also: COMPLETED if actualEnd >= plannedEnd
	    if (actualEnd != null && !actualEnd.isBefore(plannedEnd)) {
	        return LivingStatus.COMPLETED;
	    }

	    return null;
	}


  
  public static long calculateStayDuration(Booking booking) {
      LocalDate start = booking.getBookingStartDate();
      LocalDate plannedEnd = booking.getBookingEndDate();
      LocalDate actualEnd = booking.getActualEndDate();
      LocalDate today = LocalDate.now();

      if (booking.getStatus() != BookingStatus.APPROVED || start == null || plannedEnd == null) {
          return 0;
      }

      // Case 1: LEFT_EARLY
//      if (actualEnd != null && actualEnd.isBefore(plannedEnd)) {
//          return !actualEnd.isBefore(start) ? ChronoUnit.DAYS.between(start, actualEnd) : 0;
//      }
      if (actualEnd != null && actualEnd.isBefore(plannedEnd)) {
    	    if (!actualEnd.isBefore(start)) {
    	        long duration = ChronoUnit.DAYS.between(start, actualEnd);
    	        return duration == 0 ? 1 : duration; //  same-day stay counts as 1 day
    	    }
    	    return 0;
    	}


      // Case 2: CURRENTLY_LIVING
      if (actualEnd == null && (today.isEqual(start) || (today.isAfter(start) && !today.isAfter(plannedEnd)))) {
          return 0; // Currently staying, so duration isn't final yet
      }

      // Case 3: COMPLETED
//      if (actualEnd == null && today.isAfter(plannedEnd)) {
//          return !plannedEnd.isBefore(start) ? ChronoUnit.DAYS.between(start, plannedEnd) : 0;
//      }

      if (actualEnd != null && !actualEnd.isBefore(plannedEnd)) {
          if (!actualEnd.isBefore(start)) {
              long duration = ChronoUnit.DAYS.between(start, actualEnd);
              return duration == 0 ? 1 : duration;
          }
          return 0;
      }
      return 0;
  }
}