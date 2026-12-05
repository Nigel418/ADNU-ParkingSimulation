package model;

public class GeneralZone extends ParkingZone {
    public GeneralZone(String name, int capacity) {
        super(name, capacity);
    }

    @Override 
    public boolean canPark(Driver driver, Vehicle vehicle) {
        return (driver instanceof StudentDriver || driver instanceof GuestDriver || driver instanceof FacultyDriver) && vehicle instanceof Car;
    }
}