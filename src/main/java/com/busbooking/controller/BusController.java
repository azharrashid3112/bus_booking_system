package com.busbooking.controller;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.busbooking.model.BusDTO;
import com.busbooking.service.BusService;

@RestController
@RequestMapping("/api/buses")
@CrossOrigin(origins = "*")
public class BusController {

    @Autowired
    private BusService busService;

    // GET /api/buses - all buses
    @GetMapping
    public ResponseEntity<List<BusDTO>> getAllBuses() {
        return ResponseEntity.ok(busService.getAllBuses());
    }

    // GET /api/buses/search?from=Delhi&to=Patna
    @GetMapping("/search")
    public ResponseEntity<List<Map<String, Object>>> searchBuses(
            @RequestParam String from,
            @RequestParam String to) {
        return ResponseEntity.ok(busService.searchBuses(from, to));
    }

    // GET /api/buses/{busId}/seats
    @GetMapping("/{busId}/seats")
    public ResponseEntity<List<Map<String, Object>>> getSeatTypes(@PathVariable int busId) {
        return ResponseEntity.ok(busService.getSeatTypes(busId));
    }

    // ★ GET /api/buses/{busId}/seatmap?date=2025-01-01
    @GetMapping("/{busId}/seatmap")
    public ResponseEntity<Map<String, Object>> getSeatMap(
            @PathVariable int busId,
            @RequestParam String date) {
        return ResponseEntity.ok(busService.getSeatMap(busId, date));
    }

    // ★ GET /api/buses/{busId}/ratings
    @GetMapping("/{busId}/ratings")
    public ResponseEntity<List<Map<String, Object>>> getBusRatings(@PathVariable int busId) {
        return ResponseEntity.ok(busService.getBusRatings(busId));
    }

    // ★ POST /api/buses/{busId}/ratings — add a rating
    @PostMapping("/{busId}/ratings")
    public ResponseEntity<Map<String, Object>> addRating(
            @PathVariable int busId,
            @RequestBody Map<String, Object> body) {
        String passengerName = (String) body.getOrDefault("passengerName", "Anonymous");
        int rating = Integer.parseInt(String.valueOf(body.getOrDefault("rating", 4)));
        String review = (String) body.getOrDefault("review", "");
        return ResponseEntity.ok(busService.addRating(busId, passengerName, rating, review));
    }

    // ★ GET /api/buses/cancellation-policy
    @GetMapping("/cancellation-policy")
    public ResponseEntity<List<Map<String, Object>>> getCancellationPolicy() {
        return ResponseEntity.ok(busService.getCancellationPolicy());
    }

    // ★ GET /api/buses/wallet?mobile=9999999999
    @GetMapping("/wallet")
    public ResponseEntity<Map<String, Object>> getWallet(@RequestParam String mobile) {
        return ResponseEntity.ok(busService.getWallet(mobile));
    }

    // ★ GET /api/buses/referral?mobile=9999999999
    @GetMapping("/referral")
    public ResponseEntity<Map<String, Object>> getReferralCode(@RequestParam String mobile) {
        return ResponseEntity.ok(busService.generateReferralCode(mobile));
    }

    // ★ POST /api/buses/referral/apply
    @PostMapping("/referral/apply")
    public ResponseEntity<Map<String, Object>> applyReferral(@RequestBody Map<String, Object> body) {
        String mobile = (String) body.get("mobile");
        String code = (String) body.get("referralCode");
        return ResponseEntity.ok(busService.applyReferral(mobile, code));
    }

    // ★ GET /api/buses/admin/revenue
    @GetMapping("/admin/revenue")
    public ResponseEntity<Map<String, Object>> getRevenueDashboard() {
        return ResponseEntity.ok(busService.getRevenueDashboard());
    }

    // ★ POST /api/buses/admin/add — add new bus
    @PostMapping("/admin/add")
    public ResponseEntity<Map<String, Object>> addBus(@RequestBody Map<String, Object> busData) {
        return ResponseEntity.ok(busService.addBus(busData));
    }
}