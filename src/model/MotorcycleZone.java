package model;

public class MotorcycleZone extends ParkingZone {
    public MotorcycleZone(String name, int capacity) {
        super(name, capacity);
    }

    public MotorcycleZone(String name, int capacity, int initialOccupancy) {
        super(name, capacity, initialOccupancy);
    }

    @Override 
    public boolean hasFreeSlot() {
        return true;
    }

    @Override 
    public boolean canPark(Driver driver, Vehicle vehicle) {
        return vehicle instanceof Motorcycle;
    }
    
    @Override 
    public synchronized boolean park() {
        occupied++;
        return true;
    }
}