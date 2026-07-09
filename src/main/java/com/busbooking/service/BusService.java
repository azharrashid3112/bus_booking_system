package com.busbooking.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import com.busbooking.model.BusDTO;

@Service
public class BusService {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    // Hindi → English city normalization
    private static final Map<String, String> CITY_MAP = new HashMap<>();
    static {
        CITY_MAP.put("दिल्ली", "Delhi");
        CITY_MAP.put("दरभंगा", "Darbhanga");
        CITY_MAP.put("पटना", "Patna");
        CITY_MAP.put("मुजफ्फरपुर", "Muzaffarpur");
        CITY_MAP.put("लखनऊ", "Lucknow");
        CITY_MAP.put("कुशीनगर", "Kushinagar");
        CITY_MAP.put("गोपालगंज", "Gopalganj");
        CITY_MAP.put("छपरा", "Chhapra");
        CITY_MAP.put("अयोध्या", "Ayodhya");
        CITY_MAP.put("नोएडा", "Noida");
        CITY_MAP.put("करनाल", "Karnal");
        CITY_MAP.put("मधुबनी", "Madhubani");
        CITY_MAP.put("सीतामढ़ी", "Sitamarhi");
        CITY_MAP.put("फारबिसगंज", "Farbisganj");
        CITY_MAP.put("शिवहर", "Sheohar");
        CITY_MAP.put("फुलपरास", "Phulparas");
        CITY_MAP.put("झंझारपुर", "Jhanjharpur");
        CITY_MAP.put("लुधियाना", "Ludhiana");
        CITY_MAP.put("सोनीपत", "Sonipat");
        CITY_MAP.put("जयपुर", "Jaipur");
        CITY_MAP.put("आगरा", "Agra");
        CITY_MAP.put("गोरखपुर", "Gorakhpur");
        CITY_MAP.put("समस्तीपुर", "Samastipur");
        CITY_MAP.put("कुरुक्षेत्र", "Kurukshetra");
        CITY_MAP.put("पानीपत", "Panipat");
    }

    public String normalizeCity(String city) {
        city = city.trim();
        return CITY_MAP.getOrDefault(city, city);
    }

    /* =====================
       ALL BUSES
    ===================== */
    public List<BusDTO> getAllBuses() {
        String sql = "SELECT bus_id, bus_name, source, destination, available_seats, " +
                     "departure_time, arrival_time, rating, rating_count, bus_image_url, amenities FROM bus";
        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            BusDTO bus = new BusDTO();
            bus.setBusId(rs.getInt("bus_id"));
            bus.setBusName(rs.getString("bus_name"));
            bus.setSource(rs.getString("source"));
            bus.setDestination(rs.getString("destination"));
            bus.setAvailableSeats(rs.getInt("available_seats"));
            bus.setDepartureTime(rs.getString("departure_time"));
            bus.setArrivalTime(rs.getString("arrival_time"));
            bus.setRating(rs.getDouble("rating"));
            bus.setRatingCount(rs.getInt("rating_count"));
            bus.setBusImageUrl(rs.getString("bus_image_url"));
            bus.setAmenities(rs.getString("amenities"));
            return bus;
        });
    }

/* =====================
   SEARCH BUS BY ROUTE (FIXED SIMPLE VERSION)
===================== */
public List<Map<String, Object>> searchBuses(String fromCity, String toCity) {

    fromCity = normalizeCity(fromCity);
    toCity = normalizeCity(toCity);

    String sql = "SELECT bus_id, bus_name, source, destination, available_seats, " +
                 "departure_time, arrival_time, rating, rating_count, bus_image_url, amenities " +
                 "FROM bus WHERE LOWER(source)=LOWER(?) AND LOWER(destination)=LOWER(?)";

    List<Map<String, Object>> buses = jdbcTemplate.queryForList(sql, fromCity, toCity);

    // Optional: simple pricing (if needed)
    for (Map<String, Object> bus : buses) {
        double baseFare = 0;

        // agar future me fare add karoge to use kar lena
        double dynamicFare = applyDynamicPricing(baseFare);

        bus.put("dynamic_fare", dynamicFare);
        bus.put("original_fare", baseFare);
        bus.put("pricing_label", getPricingLabel());
    }

    return buses;
}

    /* =====================
       DYNAMIC PRICING
    ===================== */
    public double applyDynamicPricing(double baseFare) {
        LocalTime now = LocalTime.now();
        int hour = now.getHour();

        // Last minute booking (after 8 PM) = 20% more
        if (hour >= 20) {
            return Math.round(baseFare * 1.20 * 100.0) / 100.0;
        }
        // Early bird (before 10 AM) = 10% discount
        if (hour < 10) {
            return Math.round(baseFare * 0.90 * 100.0) / 100.0;
        }
        // Normal hours
        return baseFare;
    }

    public String getPricingLabel() {
        LocalTime now = LocalTime.now();
        int hour = now.getHour();
        if (hour >= 20) return "LAST_MINUTE_SURGE";
        if (hour < 10) return "EARLY_BIRD_DISCOUNT";
        return "NORMAL";
    }

    /* =====================
       GET SEAT TYPES FOR BUS
    ===================== */
    public List<Map<String, Object>> getSeatTypes(int busId) {
        String sql = "SELECT seat_type, available_seats, base_fare FROM bus_seat_type WHERE bus_id = ?";
        return jdbcTemplate.queryForList(sql, busId);
    }

    /* =====================
       GET SEAT MAP FOR BUS (date-aware)
    ===================== */
    public Map<String, Object> getSeatMap(int busId, String travelDate) {
        // Get all seats for bus
        String seatSql = "SELECT seat_number, seat_type, deck, position FROM bus_seat WHERE bus_id = ? ORDER BY seat_number";
        List<Map<String, Object>> allSeats = jdbcTemplate.queryForList(seatSql, busId);

        // Get booked seats for this date
        String bookedSql = "SELECT seat_number FROM booked_seat WHERE bus_id = ? AND travel_date = ?";
        List<String> bookedSeats = new ArrayList<>();
        try {
            List<Map<String, Object>> bookedRows = jdbcTemplate.queryForList(bookedSql, busId,
                    java.sql.Date.valueOf(LocalDate.parse(travelDate)));
            for (Map<String, Object> row : bookedRows) {
                bookedSeats.add((String) row.get("seat_number"));
            }
        } catch (Exception ignored) {}

        // Mark each seat as available or booked
        for (Map<String, Object> seat : allSeats) {
            String seatNum = (String) seat.get("seat_number");
            seat.put("status", bookedSeats.contains(seatNum) ? "BOOKED" : "AVAILABLE");
        }

        Map<String, Object> result = new HashMap<>();
        result.put("seats", allSeats);
        result.put("bookedCount", bookedSeats.size());
        result.put("totalSeats", allSeats.size());
        return result;
    }

    /* =====================
       GET STOP ORDER
    ===================== */
    public int getStopOrder(int busId, String city) {
        city = normalizeCity(city);
        try {
            String sql = "SELECT stop_order FROM bus_route WHERE bus_id=? AND LOWER(city_en)=LOWER(?)";
            return jdbcTemplate.queryForObject(sql, Integer.class, busId, city);
        } catch (Exception e) {
            return -1;
        }
    }

    /* =====================
       GET BUS RATINGS
    ===================== */
    public List<Map<String, Object>> getBusRatings(int busId) {
        String sql = "SELECT passenger_name, rating, review, rated_at FROM bus_rating " +
                     "WHERE bus_id = ? ORDER BY rated_at DESC LIMIT 10";
        return jdbcTemplate.queryForList(sql, busId);
    }

    /* =====================
       ADD BUS RATING
    ===================== */
    public Map<String, Object> addRating(int busId, String passengerName, int rating, String review) {
        try {
            jdbcTemplate.update(
                "INSERT INTO bus_rating (bus_id, passenger_name, rating, review) VALUES (?,?,?,?)",
                busId, passengerName, rating, review
            );
            // Update average rating in bus table
            jdbcTemplate.update(
                "UPDATE bus SET rating = (SELECT AVG(r.rating) FROM bus_rating r WHERE r.bus_id = ?), " +
                "rating_count = rating_count + 1 WHERE bus_id = ?",
                busId, busId
            );
            return Map.of("success", true, "message", "Rating submitted successfully");
        } catch (Exception e) {
            return Map.of("success", false, "message", "Error: " + e.getMessage());
        }
    }

    /* =====================
       WALLET — GET BALANCE
    ===================== */
    public Map<String, Object> getWallet(String mobile) {
        try {
            String sql = "SELECT balance FROM wallet WHERE mobile = ?";
            Double balance = jdbcTemplate.queryForObject(sql, Double.class, mobile);
            List<Map<String, Object>> txns = jdbcTemplate.queryForList(
                "SELECT amount, type, description, txn_at FROM wallet_transaction WHERE mobile=? ORDER BY txn_at DESC LIMIT 10",
                mobile
            );
            return Map.of("success", true, "balance", balance != null ? balance : 0.0, "transactions", txns);
        } catch (Exception e) {
            // Create wallet if not exists
            try {
                jdbcTemplate.update("INSERT INTO wallet (mobile, balance) VALUES (?, 0)", mobile);
            } catch (Exception ignored) {}
            return Map.of("success", true, "balance", 0.0, "transactions", new ArrayList<>());
        }
    }

    /* =====================
       WALLET — CREDIT (after cancellation)
    ===================== */
    public void creditWallet(String mobile, double amount, String description) {
        try {
            int updated = jdbcTemplate.update(
                "UPDATE wallet SET balance = balance + ? WHERE mobile = ?", amount, mobile
            );
            if (updated == 0) {
                jdbcTemplate.update("INSERT INTO wallet (mobile, balance) VALUES (?, ?)", mobile, amount);
            }
            jdbcTemplate.update(
                "INSERT INTO wallet_transaction (mobile, amount, type, description) VALUES (?,?,?,?)",
                mobile, amount, "CREDIT", description
            );
        } catch (Exception ignored) {}
    }

    /* =====================
       WALLET — DEBIT (at booking)
    ===================== */
    public boolean debitWallet(String mobile, double amount, String description) {
        try {
            int updated = jdbcTemplate.update(
                "UPDATE wallet SET balance = balance - ? WHERE mobile = ? AND balance >= ?",
                amount, mobile, amount
            );
            if (updated > 0) {
                jdbcTemplate.update(
                    "INSERT INTO wallet_transaction (mobile, amount, type, description) VALUES (?,?,?,?)",
                    mobile, amount, "DEBIT", description
                );
                return true;
            }
            return false;
        } catch (Exception e) {
            return false;
        }
    }

    /* =====================
       REFERRAL — GENERATE CODE
    ===================== */
    public Map<String, Object> generateReferralCode(String mobile) {
        String code = "REF" + mobile.substring(mobile.length() - 4) +
                      String.valueOf(System.currentTimeMillis()).substring(9);
        return Map.of("success", true, "referralCode", code, "mobile", mobile,
                      "rewardAmount", 50, "message", "Share this code! Both you and your friend get ₹50 wallet credit.");
    }

    /* =====================
       REFERRAL — APPLY CODE
    ===================== */
    public Map<String, Object> applyReferral(String referredMobile, String referralCode) {
        try {
            // Check if already referred
            int existing = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM referral WHERE referred_mobile = ?", Integer.class, referredMobile
            );
            if (existing > 0) return Map.of("success", false, "message", "Referral already used");

            // Extract referrer mobile from code (REF + last4digits + timestamp)
            if (!referralCode.startsWith("REF") || referralCode.length() < 7)
                return Map.of("success", false, "message", "Invalid referral code");

            jdbcTemplate.update(
                "INSERT INTO referral (referrer_mobile, referred_mobile, referral_code, status) VALUES (?,?,?,?)",
                "unknown", referredMobile, referralCode, "COMPLETED"
            );

            // Credit ₹50 to referred user
            creditWallet(referredMobile, 50, "Referral bonus — welcome gift");

            return Map.of("success", true, "message", "Referral applied! ₹50 added to your wallet.");
        } catch (Exception e) {
            return Map.of("success", false, "message", "Error: " + e.getMessage());
        }
    }

    /* =====================
       CANCELLATION POLICY
    ===================== */
    public List<Map<String, Object>> getCancellationPolicy() {
        return jdbcTemplate.queryForList(
            "SELECT hours_before_travel, refund_percent, description FROM cancellation_policy ORDER BY hours_before_travel DESC"
        );
    }

    /* =====================
       REVENUE DASHBOARD (Admin)
    ===================== */
    public Map<String, Object> getRevenueDashboard() {
        Map<String, Object> dashboard = new HashMap<>();

        // Total revenue
        Double totalRev = jdbcTemplate.queryForObject(
            "SELECT COALESCE(SUM(fare),0) FROM booking WHERE status='CONFIRMED'", Double.class
        );
        dashboard.put("totalRevenue", totalRev);

        // Monthly revenue (last 6 months)
        List<Map<String, Object>> monthly = jdbcTemplate.queryForList(
            "SELECT DATE_FORMAT(booked_at, '%Y-%m') as month, COALESCE(SUM(fare),0) as revenue, COUNT(*) as bookings " +
            "FROM booking WHERE status='CONFIRMED' AND booked_at >= DATE_SUB(NOW(), INTERVAL 6 MONTH) " +
            "GROUP BY month ORDER BY month"
        );
        dashboard.put("monthlyRevenue", monthly);

        // Route-wise earnings
        List<Map<String, Object>> routes = jdbcTemplate.queryForList(
            "SELECT CONCAT(from_city,' → ',to_city) as route, COUNT(*) as bookings, COALESCE(SUM(fare),0) as revenue " +
            "FROM booking WHERE status='CONFIRMED' GROUP BY from_city, to_city ORDER BY revenue DESC LIMIT 5"
        );
        dashboard.put("topRoutes", routes);

        // Popular buses
        List<Map<String, Object>> buses = jdbcTemplate.queryForList(
            "SELECT b.bus_name, COUNT(bk.booking_id) as bookings, COALESCE(SUM(bk.fare),0) as revenue " +
            "FROM bus b LEFT JOIN booking bk ON b.bus_id = bk.bus_id AND bk.status='CONFIRMED' " +
            "GROUP BY b.bus_id, b.bus_name ORDER BY bookings DESC"
        );
        dashboard.put("buswiseRevenue", buses);

        return dashboard;
    }

    /* =====================
       ADD BUS (Admin)
    ===================== */
    @SuppressWarnings("unchecked")
    public Map<String, Object> addBus(Map<String, Object> busData) {
        try {
            String name = (String) busData.get("busName");
            String source = (String) busData.get("source");
            String destination = (String) busData.get("destination");
            int seats = Integer.parseInt(String.valueOf(busData.getOrDefault("availableSeats", 50)));
            String depTime = (String) busData.getOrDefault("departureTime", "20:00");
            String arrTime = (String) busData.getOrDefault("arrivalTime", "08:00");
            double sleeperFare = Double.parseDouble(String.valueOf(busData.getOrDefault("sleeperFare", 0)));
            double chairFare = Double.parseDouble(String.valueOf(busData.getOrDefault("chairFare", 0)));
            String amenities = (String) busData.getOrDefault("amenities", "AC,Charging Point,Blanket,Water Bottle");
            String busType = (String) busData.getOrDefault("busType", "AC Sleeper + Chair");

            jdbcTemplate.update(
                "INSERT INTO bus (bus_name, source, destination, available_seats, departure_time, arrival_time, amenities) " +
                "VALUES (?,?,?,?,?,?,?)",
                name, source, destination, seats, depTime, arrTime, amenities
            );

            Integer newBusId = jdbcTemplate.queryForObject("SELECT LAST_INSERT_ID()", Integer.class);

            // ★ Insert seat types based on busType
            if (!busType.equals("AC Chair") && sleeperFare > 0) {
                jdbcTemplate.update(
                    "INSERT INTO bus_seat_type (bus_id, seat_type, available_seats, base_fare) VALUES (?,?,?,?)",
                    newBusId, "SLEEPER_AC", seats / 2, sleeperFare
                );
            }
            if (!busType.equals("AC Sleeper") && chairFare > 0) {
                jdbcTemplate.update(
                    "INSERT INTO bus_seat_type (bus_id, seat_type, available_seats, base_fare) VALUES (?,?,?,?)",
                    newBusId, "CHAIR_AC", seats / 2, chairFare
                );
            }

            // ★ Insert route stops from frontend form
            List<Map<String, Object>> routeStops = (List<Map<String, Object>>) busData.get("routeStops");
            if (routeStops != null && !routeStops.isEmpty()) {
                for (Map<String, Object> stop : routeStops) {
                    String cityEn = (String) stop.get("cityEn");
                    String cityHi = (String) stop.getOrDefault("cityHi", cityEn);
                    int stopOrder = Integer.parseInt(String.valueOf(stop.get("stopOrder")));
                    if (cityEn != null && !cityEn.isEmpty()) {
                        jdbcTemplate.update(
                            "INSERT INTO bus_route (bus_id, city_en, city_hi, stop_order) VALUES (?,?,?,?)",
                            newBusId, cityEn, cityHi, stopOrder
                        );
                    }
                }
            }

            String routeSummary = source + " → " + destination +
                (routeStops != null ? " (" + routeStops.size() + " stops)" : "");
            return Map.of("success", true, "busId", newBusId,
                    "message", "Bus added! " + routeSummary,
                    "route", routeSummary);

        } catch (Exception e) {
            return Map.of("success", false, "message", "Error: " + e.getMessage());
        }
    }
}