package model;

public abstract class Vehicle {
    protected int id;
    protected double arrivalTime;
    protected Driver driver;
    protected boolean parked;
    protected double dwellTime;

    // Per vehicle random draws are made once, to ensure every vehicle behaves identically
    protected double patience = 540.0; // how many seconds will wait for slot
    protected double meanInspectionTime; // Car and Motorcycle vary
    protected double inspectionFactor = 1.0; // random multiplier on mean

    protected double laneEntryTime; // when the vehicle joined gate lane
    protected double waitingSince; // when vehicle joins full lot
    public Vehicle(int id, double arrivalTime, Driver driver, double dwellTime) {
        this.id = id;
        this.arrivalTime = arrivalTime;
        this.driver = driver;
        this.dwellTime = dwellTime;
    }

    //getters

    public int getID() {
        return id;
    }

    public double getArrivalTime() {
        return arrivalTime;
    }

    public Driver getDriver() {
        return driver;
    }

    public boolean isParked() {
        return parked;
    }

    public void setParked(boolean parked) {
        this.parked = parked;
    }

    public double getDwellTime() {
        return dwellTime;
    }

    public double getPatience() {
        return patience;
    }

    public void setPatience(double patience) {
        this.patience = patience;
    }

    public void setMeanInspectionTime(double meanInspectionTime) {
        this.meanInspectionTime = meanInspectionTime;
    }

    public void setInspectionFactor(double inspectionFactor) {
        this.inspectionFactor = inspectionFactor;
    }

    public double getLaneEntryTime() {
        return laneEntryTime;
    }

    public void setLaneEntryTimee(double laneEntryTime) {
        this.laneEntryTime = laneEntryTime;
    }

    public double getWaitingSince() {
        return waitingSince;
    }

    public void setWaitingSince(double waitingSince) {
        this.waitingSince = waitingSince;
    }

    //hollow
    public abstract double inspectionTime();
    public abstract VehicleType getType();
}
