
package com.example.demo.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.demo.entity.Review;

public interface ReviewRepository extends JpaRepository<Review, Integer> {

    List<Review> findByHotel_IdOrderByCreatedAtDesc(int hotelId);

    boolean existsByHotel_IdAndCustomerEmail(
        int hotelId, String customerEmail
    );

    long countByHotel_Id(int hotelId);

    @Query("SELECT AVG(r.rating) FROM Review r WHERE r.hotel.id = :hotelId")
    Double getAverageRating(@Param("hotelId") int hotelId);
}
