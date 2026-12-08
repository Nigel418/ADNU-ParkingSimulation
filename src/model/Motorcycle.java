package model;

public class Motorcycle extends Vehicle {
    public Motorcycle(int id, double arrivalTime, Driver driver, double dwellTime) {
        super(id, arrivalTime, driver, dwellTime);
        this.meanInspectionTime = 20.0;
    }

    @Override 
    public double inspectionTime() {
        return meanInspectionTime * inspectionFactor;
    }
    
    @Override 
    public VehicleType getType() {
        return VehicleType.MOTORCYCLE;
    }
}