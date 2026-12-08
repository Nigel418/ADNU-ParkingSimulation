package model;

public class GeneralZone extends ParkingZone {
    public GeneralZone(String name, int capacity) {
        super(name, capacity);
    }

    public GeneralZone(String name, int capacity, int initialOccupancy) {
        super(name, capacity, initialOccupancy);
    }

    @Override 
    public boolean canPark(Driver driver, Vehicle vehicle) {
        return (driver instanceof StudentDriver || driver instanceof GuestDriver || driver instanceof FacultyDriver) && vehicle instanceof Car;
    }
}