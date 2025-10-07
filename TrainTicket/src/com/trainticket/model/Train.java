package com.trainticket.model;

import java.math.BigDecimal;
import java.sql.Time;
import java.util.Date;

public class Train {
    private Long trainId;
    private String trainNumber;
    private Long departureCityId;
    private Long arrivalCityId;
    private String departureCity;
    private String arrivalCity;
    private Time departureTime;
    private Time arrivalTime;
    private BigDecimal price;
    private Integer totalSeats;
    private Integer remainingSeats;
    private Date createdAt;
    private Date updatedAt;
    
    // 关联信息（用于显示）
    private String departureCityName;
    private String arrivalCityName;
    
    public Train() {}
    
    public Train(String trainNumber, Long departureCityId, Long arrivalCityId, 
                Time departureTime, Time arrivalTime, BigDecimal price, int totalSeats) {
        this.trainNumber = trainNumber;
        this.departureCityId = departureCityId;
        this.arrivalCityId = arrivalCityId;
        this.departureTime = departureTime;
        this.arrivalTime = arrivalTime;
        this.price = price;
        this.totalSeats = totalSeats;
        this.remainingSeats = totalSeats;
    }
    
    // Getters and Setters
    public Long getTrainId() {
        return trainId;
    }
    
    public void setTrainId(Long trainId) {
        this.trainId = trainId;
    }
    
    public String getTrainNumber() {
        return trainNumber;
    }
    
    public void setTrainNumber(String trainNumber) {
        this.trainNumber = trainNumber;
    }
    
    public Long getDepartureCityId() {
        return departureCityId;
    }
    
    public void setDepartureCityId(Long departureCityId) {
        this.departureCityId = departureCityId;
    }
    
    public Long getArrivalCityId() {
        return arrivalCityId;
    }
    
    public void setArrivalCityId(Long arrivalCityId) {
        this.arrivalCityId = arrivalCityId;
    }
    
    public String getDepartureCity() {
        return departureCity;
    }
    
    public void setDepartureCity(String departureCity) {
        this.departureCity = departureCity;
    }
    
    public String getArrivalCity() {
        return arrivalCity;
    }
    
    public void setArrivalCity(String arrivalCity) {
        this.arrivalCity = arrivalCity;
    }
    
    public Time getDepartureTime() {
        return departureTime;
    }
    
    public void setDepartureTime(Time departureTime) {
        this.departureTime = departureTime;
    }
    
    public Time getArrivalTime() {
        return arrivalTime;
    }
    
    public void setArrivalTime(Time arrivalTime) {
        this.arrivalTime = arrivalTime;
    }
    
    public BigDecimal getPrice() {
        return price;
    }
    
    public void setPrice(BigDecimal price) {
        this.price = price;
    }
    
    public Integer getTotalSeats() {
        return totalSeats;
    }
    
    public void setTotalSeats(Integer totalSeats) {
        this.totalSeats = totalSeats;
    }
    
    public Integer getRemainingSeats() {
        return remainingSeats;
    }
    
    public void setRemainingSeats(Integer remainingSeats) {
        this.remainingSeats = remainingSeats;
    }
    
    public Date getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }
    
    public Date getUpdatedAt() {
        return updatedAt;
    }
    
    public void setUpdatedAt(Date updatedAt) {
        this.updatedAt = updatedAt;
    }
    
    public String getDepartureCityName() {
        return departureCityName;
    }
    
    public void setDepartureCityName(String departureCityName) {
        this.departureCityName = departureCityName;
    }
    
    public String getArrivalCityName() {
        return arrivalCityName;
    }
    
    public void setArrivalCityName(String arrivalCityName) {
        this.arrivalCityName = arrivalCityName;
    }
} 