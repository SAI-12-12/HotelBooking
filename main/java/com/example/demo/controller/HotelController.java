
package com.example.demo.controller;

import java.util.List;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.entity.Hotel;
import com.example.demo.repository.HotelRepository;

@RestController
public class HotelController {

    private final HotelRepository repo;

    public HotelController(HotelRepository repo) {
        this.repo = repo;
    }

    @PostMapping("/addHotel")
    public Hotel addHotel(@RequestBody Hotel hotel) {
        return repo.save(hotel);
    }

    @GetMapping("/allHotels")
    public List<Hotel> getHotels() {
        return repo.findAll();
    }

    // Update Hotel
    @PutMapping("/updateHotel/{id}")
    public Hotel updateHotel(@PathVariable int id,
                             @RequestBody Hotel newHotel) {

        Hotel oldHotel = repo.findById(id).orElse(null);

        if (oldHotel != null) {

            oldHotel.setHotelName(newHotel.getHotelName());
            oldHotel.setLocation(newHotel.getLocation());
            oldHotel.setPrice(newHotel.getPrice());

            return repo.save(oldHotel);
        }

        return null;
    }
    
    
    @DeleteMapping("/deleteHotel/{id}")
    public String deleteHotel(@PathVariable int id) {

        repo.deleteById(id);

        return "Hotel deleted successfully";
    }
}
