package model;

public class Motorcycle extends Vehicle {
    public Motorcycle(int id, double arrivalTime, Driver driver, double dwellTime) {
        super(id, arrivalTime, driver, dwellTime);
    }

    @Override 
    public double inspectionTime() {
        return 20.0;
    }
    
    @Override 
    public VehicleType getType() {
        return VehicleType.MOTORCYCLE;
    }
}