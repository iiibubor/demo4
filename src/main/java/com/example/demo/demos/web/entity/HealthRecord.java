package com.example.demo.demos.web.entity;

import java.sql.Timestamp;

public class HealthRecord {
    private Integer id;
    private Integer userId;
    private Float temperature;
    private Integer heartRate;
    private Integer bloodPressureHigh;
    private Integer bloodPressureLow;
    private Float weight;
    private String skinStatus;
    private String sleepQuality;
    private Timestamp recordTime;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public Integer getUserId() { return userId; }
    public void setUserId(Integer userId) { this.userId = userId; }
    public Float getTemperature() { return temperature; }
    public void setTemperature(Float temperature) { this.temperature = temperature; }
    public Integer getHeartRate() { return heartRate; }
    public void setHeartRate(Integer heartRate) { this.heartRate = heartRate; }
    public Integer getBloodPressureHigh() { return bloodPressureHigh; }
    public void setBloodPressureHigh(Integer bloodPressureHigh) { this.bloodPressureHigh = bloodPressureHigh; }
    public Integer getBloodPressureLow() { return bloodPressureLow; }
    public void setBloodPressureLow(Integer bloodPressureLow) { this.bloodPressureLow = bloodPressureLow; }
    public Float getWeight() { return weight; }
    public void setWeight(Float weight) { this.weight = weight; }
    public String getSkinStatus() { return skinStatus; }
    public void setSkinStatus(String skinStatus) { this.skinStatus = skinStatus; }
    public String getSleepQuality() { return sleepQuality; }
    public void setSleepQuality(String sleepQuality) { this.sleepQuality = sleepQuality; }
    public Timestamp getRecordTime() { return recordTime; }
    public void setRecordTime(Timestamp recordTime) { this.recordTime = recordTime; }
}