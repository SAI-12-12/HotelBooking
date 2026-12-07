package com.example.demo.controller;

import java.math.BigDecimal;
import java.security.Principal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

import jakarta.servlet.http.HttpServletResponse;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.server.ResponseStatusException;

import com.example.demo.entity.Booking;
import com.example.demo.entity.Hotel;
import com.example.demo.repository.BookingRepository;
import com.example.demo.repository.HotelRepository;

import com.lowagie.text.Document;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import com.lowagie.text.Element;
import com.lowagie.text.PageSize;
import com.lowagie.text.Rectangle;
import java.awt.Color;

@Controller
public class BookingController {

    private final BookingRepository bookingRepo;
    private final HotelRepository hotelRepo;

    public BookingController(
            BookingRepository bookingRepo,
            HotelRepository hotelRepo) {

        this.bookingRepo = bookingRepo;
        this.hotelRepo = hotelRepo;
    }

    // =====================================
    // OPEN BOOKING FORM
    // =====================================

    @GetMapping("/book/{hotelId}")
    public String bookingForm(
            @PathVariable int hotelId,
            Model model) {

        Hotel hotel = hotelRepo.findById(hotelId).orElse(null);

        if (hotel == null) {
            return "redirect:/";
        }

        model.addAttribute("hotel", hotel);
        model.addAttribute("booking", new Booking());
        model.addAttribute("today", LocalDate.now());

        return "booking";
    }

    // =====================================
    // SAVE BOOKING AND GENERATE REFERENCE
    // =====================================

    @PostMapping("/book/{hotelId}")
    public String saveBooking(
            @PathVariable int hotelId,
            @ModelAttribute Booking booking,
            Model model,
            Principal principal) {

        Hotel hotel = hotelRepo.findById(hotelId).orElse(null);

        if (hotel == null) {
            return "redirect:/";
        }

        booking.setCustomerEmail(principal.getName());

        // Validate booking details
        if (booking.getCheckInDate() == null ||
            booking.getCheckOutDate() == null ||
            booking.getCheckInDate().isBefore(LocalDate.now()) ||
            !booking.getCheckOutDate().isAfter(
                    booking.getCheckInDate()) ||
            booking.getGuests() < 1 ||
            booking.getCustomerName() == null ||
            booking.getCustomerName().isBlank()) {

            model.addAttribute("hotel", hotel);
            model.addAttribute("booking", booking);
            model.addAttribute("today", LocalDate.now());

            model.addAttribute(
                    "error",
                    "Please enter valid booking details and dates.");

            return "booking";
        }

        // Check availability
        boolean alreadyBooked = bookingRepo
                .existsByHotelAndStatusNotAndCheckInDateLessThanAndCheckOutDateGreaterThan(
                        hotel,
                        "CANCELLED",
                        booking.getCheckOutDate(),
                        booking.getCheckInDate()
                );

        if (alreadyBooked) {

            model.addAttribute("hotel", hotel);
            model.addAttribute("booking", booking);
            model.addAttribute("today", LocalDate.now());

            model.addAttribute(
                    "error",
                    "Sorry! This hotel is already booked for the selected dates.");

            return "booking";
        }

        // Calculate nights
        long nights = ChronoUnit.DAYS.between(
                booking.getCheckInDate(),
                booking.getCheckOutDate()
        );

        // Calculate total price
        BigDecimal total = BigDecimal.valueOf(hotel.getPrice())
                .multiply(BigDecimal.valueOf(nights));

        // Set trusted booking details on the server
        booking.setId(0);
        booking.setBookingReference(null);
        booking.setCustomerEmail(principal.getName());
        booking.setHotel(hotel);
        booking.setTotalPrice(total);
        booking.setStatus("CONFIRMED");

        // First save generates the database ID
        Booking savedBooking = bookingRepo.save(booking);

        // Generate unique booking reference
        String reference = "GS-" + LocalDate.now().getYear()
                + "-" + String.format("%06d", savedBooking.getId());

        savedBooking.setBookingReference(reference);

        // Save the reference in database
        savedBooking = bookingRepo.save(savedBooking);

        // Redirect to receipt page
        return "redirect:/booking/confirmation/" + savedBooking.getId();
    }

    // =====================================
    // CUSTOMER: VIEW OWN BOOKINGS
    // =====================================

    @GetMapping("/myBookings")
    public String myBookings(
            Model model,
            Principal principal) {

        List<Booking> bookings =
                bookingRepo.findByCustomerEmailOrderByCheckInDateDesc(
                        principal.getName()
                );

        model.addAttribute("bookings", bookings);
        model.addAttribute("today", LocalDate.now());

        return "mybookings";
    }

    // =====================================
    // CUSTOMER: CANCEL OWN BOOKING
    // =====================================

    @PostMapping("/cancelMyBooking/{id}")
    public String cancelMyBooking(
            @PathVariable int id,
            Principal principal,
            RedirectAttributes redirectAttributes) {

        Booking booking = bookingRepo.findById(id).orElse(null);

        if (booking == null) {

            redirectAttributes.addFlashAttribute(
                    "error", "Booking not found.");

            return "redirect:/myBookings";
        }

        if (booking.getCustomerEmail() == null ||
            !booking.getCustomerEmail().equalsIgnoreCase(
                    principal.getName())) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    "You cannot cancel another customer's booking.");

            return "redirect:/myBookings";
        }

        if ("CANCELLED".equalsIgnoreCase(booking.getStatus())) {

            redirectAttributes.addFlashAttribute(
                    "error", "This booking is already cancelled.");

            return "redirect:/myBookings";
        }

        if (booking.getCheckInDate() == null ||
            booking.getCheckInDate().isBefore(LocalDate.now())) {

            redirectAttributes.addFlashAttribute(
                    "error", "Past bookings cannot be cancelled.");

            return "redirect:/myBookings";
        }

        booking.setStatus("CANCELLED");
        bookingRepo.save(booking);

        redirectAttributes.addFlashAttribute(
                "success", "Booking cancelled successfully.");

        return "redirect:/myBookings";
    }

    // =====================================
    // VIEW BOOKING CONFIRMATION / RECEIPT
    // =====================================

    @GetMapping("/booking/confirmation/{id}")
    public String bookingConfirmation(
            @PathVariable int id,
            Authentication authentication,
            Model model) {

        Booking booking = getAuthorizedBooking(id, authentication);

        model.addAttribute("booking", booking);

        // Support older bookings created before reference numbers existed
        String reference = booking.getBookingReference() != null
                ? booking.getBookingReference()
                : "GS-LEGACY-" + booking.getId();

        model.addAttribute("bookingReference", reference);

        return "booking-confirmation";
    }

    // =====================================
    // DOWNLOAD BOOKING CONFIRMATION AS PDF
    // =====================================

    @GetMapping("/booking/confirmation/{id}/download")
    public void downloadConfirmation(
            @PathVariable int id,
            Authentication authentication,
            HttpServletResponse response) throws Exception {

        Booking booking = getAuthorizedBooking(id, authentication);

        String reference = booking.getBookingReference() != null
                ? booking.getBookingReference()
                : "GS-LEGACY-" + booking.getId();

        response.setContentType("application/pdf");

        response.setHeader(
                "Content-Disposition",
                "attachment; filename=GrandStay-" + reference + ".pdf"
        );

        Document document = new Document(PageSize.A4);

        PdfWriter.getInstance(document, response.getOutputStream());

        document.open();

        Font titleFont = FontFactory.getFont(
                FontFactory.HELVETICA_BOLD,
                22,
                new Color(23, 37, 84)
        );

        Font headingFont = FontFactory.getFont(
                FontFactory.HELVETICA_BOLD,
                12
        );

        Font normalFont = FontFactory.getFont(
                FontFactory.HELVETICA,
                11
        );

        Paragraph title = new Paragraph(
                "GRANDSTAY",
                titleFont
        );

        title.setAlignment(Element.ALIGN_CENTER);
        document.add(title);

        Paragraph subtitle = new Paragraph(
                "HOTEL BOOKING CONFIRMATION",
                headingFont
        );

        subtitle.setAlignment(Element.ALIGN_CENTER);
        document.add(subtitle);

        document.add(new Paragraph(" "));
        document.add(new Paragraph(
                "Booking Reference: " + reference,
                headingFont
        ));

        document.add(new Paragraph(" "));

        PdfPTable table = new PdfPTable(2);
        table.setWidthPercentage(100);
        table.setWidths(new float[]{35, 65});

        addPdfRow(table, "Customer Name",
                booking.getCustomerName(), headingFont, normalFont);

        addPdfRow(table, "Customer Email",
                booking.getCustomerEmail(), headingFont, normalFont);

        addPdfRow(table, "Hotel Name",
                booking.getHotel().getHotelName(), headingFont, normalFont);

        addPdfRow(table, "Location",
                booking.getHotel().getLocation(), headingFont, normalFont);

        addPdfRow(table, "Check-in Date",
                booking.getCheckInDate().toString(), headingFont, normalFont);

        addPdfRow(table, "Check-out Date",
                booking.getCheckOutDate().toString(), headingFont, normalFont);

        addPdfRow(table, "Guests",
                String.valueOf(booking.getGuests()), headingFont, normalFont);

        addPdfRow(table, "Total Price",
                "INR " + booking.getTotalPrice(), headingFont, normalFont);

        addPdfRow(table, "Booking Status",
                booking.getStatus(), headingFont, normalFont);

        document.add(table);

        document.add(new Paragraph(" "));
        Paragraph footer = new Paragraph(
                "Thank you for choosing GrandStay. We wish you a pleasant stay!",
                normalFont
        );

        footer.setAlignment(Element.ALIGN_CENTER);
        document.add(footer);

        document.close();
    }

    // =====================================
    // PDF TABLE ROW HELPER
    // =====================================

    private void addPdfRow(
            PdfPTable table,
            String label,
            String value,
            Font headingFont,
            Font normalFont) {

        PdfPCell labelCell = new PdfPCell(
                new Phrase(label, headingFont)
        );

        labelCell.setPadding(9);
        labelCell.setBackgroundColor(new Color(235, 239, 247));

        PdfPCell valueCell = new PdfPCell(
                new Phrase(value == null ? "" : value, normalFont)
        );

        valueCell.setPadding(9);

        table.addCell(labelCell);
        table.addCell(valueCell);
    }

    // =====================================
    // CHECK BOOKING OWNERSHIP
    // =====================================

    private Booking getAuthorizedBooking(
            int id,
            Authentication authentication) {

        Booking booking = bookingRepo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Booking not found"
                ));

        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_ADMIN"));

        boolean isOwner = booking.getCustomerEmail() != null
                && booking.getCustomerEmail().equalsIgnoreCase(
                        authentication.getName());

        if (!isAdmin && !isOwner) {
            throw new AccessDeniedException(
                    "You are not allowed to view this booking.");
        }

        return booking;
    }

    // =====================================
    // ADMIN: VIEW ALL BOOKINGS
    // =====================================

    @GetMapping("/allBookings")
    public String viewAllBookings(Model model) {

        model.addAttribute("bookings", bookingRepo.findAll());

        return "allbookings";
    }

    // =====================================
    // ADMIN: PERMANENTLY DELETE BOOKING
    // =====================================

    @PostMapping("/deleteBooking/{id}")
    public String deleteBooking(
            @PathVariable int id,
            RedirectAttributes redirectAttributes) {

        if (bookingRepo.existsById(id)) {

            bookingRepo.deleteById(id);

            redirectAttributes.addFlashAttribute(
                    "success", "Booking deleted successfully.");

        } else {

            redirectAttributes.addFlashAttribute(
                    "error", "Booking not found.");
        }

        return "redirect:/allBookings";
    }
}