package com.busbooking.model;

public class BookingRequest {
    private int busId;
    private String seatType;
    private String passengerName;
    private int seats;
    private String mobile;
    private String email;
    private String fromCity;
    private String toCity;
    private String travelDate;
    private double fare;
    private String promoCode;
    // ★ New fields
    private boolean useWallet;
    private double walletAmount;
    private String referralCode;

    public int getBusId() { return busId; }
    public void setBusId(int busId) { this.busId = busId; }

    public String getSeatType() { return seatType; }
    public void setSeatType(String seatType) { this.seatType = seatType; }

    public String getPassengerName() { return passengerName; }
    public void setPassengerName(String passengerName) { this.passengerName = passengerName; }

    public int getSeats() { return seats; }
    public void setSeats(int seats) { this.seats = seats; }

    public String getMobile() { return mobile; }
    public void setMobile(String mobile) { this.mobile = mobile; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getFromCity() { return fromCity; }
    public void setFromCity(String fromCity) { this.fromCity = fromCity; }

    public String getToCity() { return toCity; }
    public void setToCity(String toCity) { this.toCity = toCity; }

    public String getTravelDate() { return travelDate; }
    public void setTravelDate(String travelDate) { this.travelDate = travelDate; }

    public double getFare() { return fare; }
    public void setFare(double fare) { this.fare = fare; }

    public String getPromoCode() { return promoCode; }
    public void setPromoCode(String promoCode) { this.promoCode = promoCode; }

    public boolean isUseWallet() { return useWallet; }
    public void setUseWallet(boolean useWallet) { this.useWallet = useWallet; }

    public double getWalletAmount() { return walletAmount; }
    public void setWalletAmount(double walletAmount) { this.walletAmount = walletAmount; }

    public String getReferralCode() { return referralCode; }
    public void setReferralCode(String referralCode) { this.referralCode = referralCode; }
}