package com.foodshare.dto;

import java.util.Map;

public class StatisticsResponse {
    private long totalDonations;
    private long availableDonations;
    private long requestedDonations;
    private long acceptedDonations;
    private long collectedDonations;
    private long expiredDonations;
    private double totalQuantityPostedKg;
    private double totalQuantityCollectedKg;
    private long totalServingsSaved;
    private long totalDonors;
    private long totalNgos;
    private long totalCollectionRequests;
    private Map<String, Long> donationsByFoodType;

    public long getTotalDonations() {
        return totalDonations;
    }

    public void setTotalDonations(long totalDonations) {
        this.totalDonations = totalDonations;
    }

    public long getAvailableDonations() {
        return availableDonations;
    }

    public void setAvailableDonations(long availableDonations) {
        this.availableDonations = availableDonations;
    }

    public long getRequestedDonations() {
        return requestedDonations;
    }

    public void setRequestedDonations(long requestedDonations) {
        this.requestedDonations = requestedDonations;
    }

    public long getAcceptedDonations() {
        return acceptedDonations;
    }

    public void setAcceptedDonations(long acceptedDonations) {
        this.acceptedDonations = acceptedDonations;
    }

    public long getCollectedDonations() {
        return collectedDonations;
    }

    public void setCollectedDonations(long collectedDonations) {
        this.collectedDonations = collectedDonations;
    }

    public long getExpiredDonations() {
        return expiredDonations;
    }

    public void setExpiredDonations(long expiredDonations) {
        this.expiredDonations = expiredDonations;
    }

    public double getTotalQuantityPostedKg() {
        return totalQuantityPostedKg;
    }

    public void setTotalQuantityPostedKg(double totalQuantityPostedKg) {
        this.totalQuantityPostedKg = totalQuantityPostedKg;
    }

    public double getTotalQuantityCollectedKg() {
        return totalQuantityCollectedKg;
    }

    public void setTotalQuantityCollectedKg(double totalQuantityCollectedKg) {
        this.totalQuantityCollectedKg = totalQuantityCollectedKg;
    }

    public long getTotalServingsSaved() {
        return totalServingsSaved;
    }

    public void setTotalServingsSaved(long totalServingsSaved) {
        this.totalServingsSaved = totalServingsSaved;
    }

    public long getTotalDonors() {
        return totalDonors;
    }

    public void setTotalDonors(long totalDonors) {
        this.totalDonors = totalDonors;
    }

    public long getTotalNgos() {
        return totalNgos;
    }

    public void setTotalNgos(long totalNgos) {
        this.totalNgos = totalNgos;
    }

    public long getTotalCollectionRequests() {
        return totalCollectionRequests;
    }

    public void setTotalCollectionRequests(long totalCollectionRequests) {
        this.totalCollectionRequests = totalCollectionRequests;
    }

    public Map<String, Long> getDonationsByFoodType() {
        return donationsByFoodType;
    }

    public void setDonationsByFoodType(Map<String, Long> donationsByFoodType) {
        this.donationsByFoodType = donationsByFoodType;
    }
}
