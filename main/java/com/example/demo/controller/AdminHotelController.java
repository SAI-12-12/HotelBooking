
package com.example.demo.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;

import com.example.demo.entity.Hotel;
import com.example.demo.repository.HotelRepository;

@Controller
public class AdminHotelController {

    private final HotelRepository hotelRepo;

    public AdminHotelController(HotelRepository hotelRepo) {
        this.hotelRepo = hotelRepo;
    }

    // Display Add Hotel Form
    @GetMapping("/admin/add-hotel")
    public String showAddHotelForm(Model model) {

        model.addAttribute("hotel", new Hotel());

        return "addhotel";
    }

    // Save New Hotel
    @PostMapping("/admin/save-hotel")
    public String saveHotel(
            @ModelAttribute Hotel hotel,
            Model model) {

        if (hotel.getHotelName() == null ||
            hotel.getHotelName().isBlank() ||
            hotel.getLocation() == null ||
            hotel.getLocation().isBlank() ||
            hotel.getPrice() <= 0 ||
            hotel.getImageUrl() == null ||
            hotel.getImageUrl().isBlank()) {

            model.addAttribute("hotel", hotel);
            model.addAttribute("error",
                    "Please enter valid hotel details.");

            return "addhotel";
        }

        hotelRepo.save(hotel);

        return "redirect:/";
    }

    // Display Edit Hotel Form
    @GetMapping("/admin/edit-hotel/{id}")
    public String editHotel(
            @PathVariable int id,
            Model model) {

        Hotel hotel = hotelRepo.findById(id).orElse(null);

        if (hotel == null) {
            return "redirect:/";
        }

        model.addAttribute("hotel", hotel);

        return "edithotel";
    }

    // Update Hotel
    @PostMapping("/admin/update-hotel/{id}")
    public String updateHotel(
            @PathVariable int id,
            @ModelAttribute Hotel hotel,
            Model model) {

        Hotel existingHotel = hotelRepo.findById(id).orElse(null);

        if (existingHotel == null) {
            return "redirect:/";
        }

        if (hotel.getHotelName() == null ||
            hotel.getHotelName().isBlank() ||
            hotel.getLocation() == null ||
            hotel.getLocation().isBlank() ||
            hotel.getPrice() <= 0 ||
            hotel.getImageUrl() == null ||
            hotel.getImageUrl().isBlank()) {

            hotel.setId(id);
            model.addAttribute("hotel", hotel);
            model.addAttribute("error",
                    "Please enter valid hotel details.");

            return "edithotel";
        }

        existingHotel.setHotelName(hotel.getHotelName());
        existingHotel.setLocation(hotel.getLocation());
        existingHotel.setPrice(hotel.getPrice());
        existingHotel.setImageUrl(hotel.getImageUrl());
        existingHotel.setRating(hotel.getRating());
        existingHotel.setDescription(hotel.getDescription());

        hotelRepo.save(existingHotel);

        return "redirect:/";
    }

    // Delete Hotel
    @PostMapping("/admin/delete-hotel/{id}")
    public String deleteHotel(@PathVariable int id) {

        if (hotelRepo.existsById(id)) {
            hotelRepo.deleteById(id);
        }

        return "redirect:/";
    }
}
