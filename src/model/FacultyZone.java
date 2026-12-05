package model;

public class FacultyZone extends ParkingZone {
    public FacultyZone(String name, int capacity) {
        super(name, capacity);
    }

    @Override 
    public boolean canPark(Driver driver, Vehicle vehicle) {
            return driver instanceof FacultyDriver && vehicle instanceof Car;
    }
}