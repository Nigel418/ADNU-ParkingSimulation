package model;

public abstract class Vehicle {
    protected int id;
    protected double arrivalTime;
    public Driver driver;
    protected boolean parked;

    public Vehicle(int id, double arrivalTime, Driver driver) {
        this.id = id;
        this.arrivalTime = arrivalTime;
        this.driver = driver;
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

    //hollow
    public abstract double inspectionTime();
    public abstract VehicleType getType();
}
