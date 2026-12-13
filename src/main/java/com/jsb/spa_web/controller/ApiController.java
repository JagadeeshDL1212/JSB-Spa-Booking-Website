package com.jsb.spa_web.controller;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

import com.jsb.dao.BookingApiDAO;
import com.jsb.dao.ClientDAO;
import com.jsb.dao.SlotDAO;
import com.jsb.dao.TherapistDAO;
import com.jsb.dao.TherapyDAO;
import com.jsb.model.Client;
import com.jsb.model.Slot;
import com.jsb.model.Therapist;
import com.jsb.model.Therapy;

/**
 * REST API for the J's Spa website.
 * The old Main.java menus are now these endpoints; the DAO classes are reused.
 */
@RestController
@RequestMapping("/api")
public class ApiController {

    private final ClientDAO clientDAO = new ClientDAO();
    private final TherapyDAO therapyDAO = new TherapyDAO();
    private final TherapistDAO therapistDAO = new TherapistDAO();
    private final SlotDAO slotDAO = new SlotDAO();
    private final BookingApiDAO bookingDAO = new BookingApiDAO();

    private static final String EMAIL_REGEX = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$";

    // ---------- request bodies ----------
    public record RegisterRequest(String name, String phone, String email,
                                  String password, String gender) {}
    public record LoginRequest(String email, String password) {}
    public record BookRequest(int therapyId, int slotId) {}

    // ---------- helpers ----------
    private ResponseEntity<?> error(HttpStatus status, String message) {
        Map<String, Object> body = new HashMap<>();
        body.put("error", message);
        return ResponseEntity.status(status).body(body);
    }

    private ResponseEntity<?> message(String message) {
        Map<String, Object> body = new HashMap<>();
        body.put("message", message);
        return ResponseEntity.ok(body);
    }

    private Integer currentClientId(HttpSession session) {
        Object id = session.getAttribute("clientId");
        return (id instanceof Integer) ? (Integer) id : null;
    }

    private String clean(String s) {
        return s == null ? "" : s.trim();
    }

    // ---------- account ----------
    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterRequest req) {

        String name = clean(req.name());
        String phone = clean(req.phone());
        String email = clean(req.email());
        String password = req.password() == null ? "" : req.password();
        String gender = clean(req.gender());

        if (name.isEmpty() || phone.isEmpty() || email.isEmpty()
                || password.isEmpty() || gender.isEmpty()) {
            return error(HttpStatus.BAD_REQUEST, "All fields are required.");
        }
        if (!phone.matches("[0-9]{10}")) {
            return error(HttpStatus.BAD_REQUEST, "Enter a valid 10-digit phone number.");
        }
        if (!email.matches(EMAIL_REGEX)) {
            return error(HttpStatus.BAD_REQUEST, "Enter a valid email address.");
        }
        if (password.length() < 6) {
            return error(HttpStatus.BAD_REQUEST, "Password must contain at least 6 characters.");
        }
        if (clientDAO.emailExists(email)) {
            return error(HttpStatus.CONFLICT, "This email is already registered.");
        }

        Client client = new Client(name, phone, email, password, gender);

        if (clientDAO.registerClient(client)) {
            return message("Registration successful. Please log in.");
        }
        return error(HttpStatus.INTERNAL_SERVER_ERROR, "Registration failed. Please try again.");
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest req, HttpServletRequest request) {

        String email = clean(req.email());
        String password = req.password() == null ? "" : req.password();

        if (email.isEmpty() || password.isEmpty()) {
            return error(HttpStatus.BAD_REQUEST, "Email and password are required.");
        }
        if (!email.matches(EMAIL_REGEX)) {
            return error(HttpStatus.BAD_REQUEST, "Invalid email format.");
        }

        Client client = clientDAO.loginClient(email, password);

        if (client == null) {
            return error(HttpStatus.UNAUTHORIZED, "Invalid email or password.");
        }

        HttpSession session = request.getSession(true);
        request.changeSessionId();
        session.setAttribute("clientId", client.getClientId());
        session.setAttribute("clientName", client.getName());

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("loggedIn", true);
        body.put("name", client.getName());
        return ResponseEntity.ok(body);
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout(HttpSession session) {
        session.invalidate();
        return message("Logged out successfully.");
    }

    @GetMapping("/me")
    public ResponseEntity<?> me(HttpSession session) {
        Map<String, Object> body = new LinkedHashMap<>();
        Integer id = currentClientId(session);
        body.put("loggedIn", id != null);
        body.put("name", id != null ? session.getAttribute("clientName") : null);
        return ResponseEntity.ok(body);
    }

    // ---------- public data ----------
    @GetMapping("/therapies")
    public ResponseEntity<?> therapies() {
        List<Map<String, Object>> list = new ArrayList<>();
        for (Therapy t : therapyDAO.getAllTherapies()) {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("therapyId", t.getTherapyId());
            m.put("name", t.getTherapyName());
            m.put("description", t.getDescription());
            m.put("duration", t.getDurationMinutes());
            m.put("price", t.getPrice());
            list.add(m);
        }
        return ResponseEntity.ok(list);
    }

    @GetMapping("/therapists")
    public ResponseEntity<?> therapists() {
        List<Map<String, Object>> list = new ArrayList<>();
        for (Therapist t : therapistDAO.getAllTherapists()) {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("therapistId", t.getTherapistId());
            m.put("name", t.getName());
            m.put("specialization", t.getSpecialization());
            list.add(m);
        }
        return ResponseEntity.ok(list);
    }

    // ---------- slots (login required) ----------
    @GetMapping("/slots")
    public ResponseEntity<?> slots(@RequestParam("date") String dateText, HttpSession session) {

        if (currentClientId(session) == null) {
            return error(HttpStatus.UNAUTHORIZED, "Please log in first.");
        }

        LocalDate date;
        try {
            date = LocalDate.parse(dateText.trim());
        } catch (DateTimeParseException e) {
            return error(HttpStatus.BAD_REQUEST, "Invalid date format. Use YYYY-MM-DD.");
        }

        LocalDate today = LocalDate.now();
        LocalDate lastDate = today.plusMonths(1)
            .withDayOfMonth(today.plusMonths(1).lengthOfMonth());

        if (date.isBefore(today)) {
            return error(HttpStatus.BAD_REQUEST, "Past dates are not allowed.");
        }
        if (date.isAfter(lastDate)) {
            return error(HttpStatus.BAD_REQUEST, "Booking is allowed only for this month and next month.");
        }
        if (date.getDayOfWeek() == DayOfWeek.SUNDAY) {
            return error(HttpStatus.BAD_REQUEST, "Holiday! The spa is closed on Sundays.");
        }

        slotDAO.generateSlotsForDate(date);

        Map<Integer, Therapist> therapistMap = new HashMap<>();
        for (Therapist t : therapistDAO.getAllTherapists()) {
            therapistMap.put(t.getTherapistId(), t);
        }

        List<Map<String, Object>> list = new ArrayList<>();
        for (Slot s : slotDAO.getAvailableSlots(date)) {
            Map<String, Object> m = new LinkedHashMap<>();
            Therapist t = therapistMap.get(s.getTherapistId());
            m.put("slotId", s.getSlotId());
            m.put("therapistId", s.getTherapistId());
            m.put("therapist", t != null ? t.getName() : "Therapist " + s.getTherapistId());
            m.put("specialization", t != null ? t.getSpecialization() : "");
            m.put("startTime", s.getStartTime().toString());
            m.put("endTime", s.getEndTime().toString());
            list.add(m);
        }
        return ResponseEntity.ok(list);
    }

    // ---------- bookings (login required) ----------
    @PostMapping("/bookings")
    public ResponseEntity<?> book(@RequestBody BookRequest req, HttpSession session) {

        Integer clientId = currentClientId(session);
        if (clientId == null) {
            return error(HttpStatus.UNAUTHORIZED, "Please log in first.");
        }

        String err = bookingDAO.createBooking(clientId, req.therapyId(), req.slotId());
        if (err != null) {
            return error(HttpStatus.CONFLICT, err);
        }
        return message("Booking successful!");
    }

    @GetMapping("/bookings")
    public ResponseEntity<?> history(HttpSession session) {

        Integer clientId = currentClientId(session);
        if (clientId == null) {
            return error(HttpStatus.UNAUTHORIZED, "Please log in first.");
        }
        return ResponseEntity.ok(bookingDAO.getHistory(clientId));
    }

    @PostMapping("/bookings/{id}/cancel")
    public ResponseEntity<?> cancel(@PathVariable("id") int bookingId, HttpSession session) {

        Integer clientId = currentClientId(session);
        if (clientId == null) {
            return error(HttpStatus.UNAUTHORIZED, "Please log in first.");
        }

        String err = bookingDAO.cancelBooking(bookingId, clientId);
        if (err != null) {
            return error(HttpStatus.CONFLICT, err);
        }
        return message("Booking cancelled successfully!");
    }
}
