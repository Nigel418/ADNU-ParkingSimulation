package model;

public class Car extends Vehicle {
    public Car(int id, double arrivalTime, Driver driver) {
        super(id, arrivalTime, driver);
    }

    @Override 

    public double inspectionTime() {
        return 30.0;
    }

    @Override 
    public VehicleType getType() {
        return VehicleType.CAR;
    }
}