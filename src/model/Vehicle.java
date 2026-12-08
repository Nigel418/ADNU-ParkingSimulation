package model;

public abstract class Vehicle {
    protected int id;
    protected double arrivalTime;
    public Driver driver;
    protected boolean parked;
    protected double dwellTime;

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

    //hollow
    public abstract double inspectionTime();
    public abstract VehicleType getType();
}
