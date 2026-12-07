
package com.example.demo.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.demo.entity.Booking;
import com.example.demo.entity.Hotel;

public interface BookingRepository extends JpaRepository<Booking, Integer> {

    // =====================================
    // FIND AVAILABLE HOTELS
    // Ignore cancelled bookings
    // =====================================

    @Query("SELECT h FROM Hotel h WHERE NOT EXISTS (" +
           "SELECT b FROM Booking b WHERE b.hotel = h " +
           "AND b.status <> 'CANCELLED' " +
           "AND b.checkInDate < :checkOutDate " +
           "AND b.checkOutDate > :checkInDate)")
    List<Hotel> findAvailableHotels(
            @Param("checkInDate") LocalDate checkInDate,
            @Param("checkOutDate") LocalDate checkOutDate
    );

    // =====================================
    // CHECK HOTEL BOOKING AVAILABILITY
    // Ignore cancelled bookings
    // =====================================

    boolean existsByHotelAndStatusNotAndCheckInDateLessThanAndCheckOutDateGreaterThan(
            Hotel hotel,
            String status,
            LocalDate checkOutDate,
            LocalDate checkInDate
    );

    // =====================================
    // CHECK BOOKINGS BEFORE HOTEL DELETION
    // =====================================

    boolean existsByHotel_Id(int hotelId);

    // =====================================
    // CUSTOMER: FIND OWN BOOKINGS
    // =====================================

    List<Booking> findByCustomerEmailOrderByCheckInDateDesc(
            String customerEmail
    );

    // =====================================
    // ADMIN DASHBOARD STATISTICS
    // =====================================

    // Count confirmed bookings
    long countByStatus(String status);

    // Total revenue from confirmed bookings
    @Query("SELECT COALESCE(SUM(b.totalPrice), 0) " +
           "FROM Booking b WHERE b.status = 'CONFIRMED'")
    java.math.BigDecimal getTotalRevenue();

}