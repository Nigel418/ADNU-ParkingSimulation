package model;

public abstract class ParkingZone {

    public static final String ALINGAL_BACK = "Alingal Building (Back)";
    public static final String ALINGAL_FRONT_FACULTY = "Alingal Building (Front Faculty)";
    public static final String ALINGAL_FRONT = "Alingal Building (Front)";
    public static final String BELARDO = "Belardo Building";
    public static final String COCO_CAFE = "Coco Cafe";
    public static final String DOLAN = "Dolan Building";
    public static final String TENNIS_COURT = "Tennis Court";

    protected String name;
    protected int capacity;
    protected int occupied;
    protected int initialOccupancy;

    public ParkingZone(String name, int capacity) {
        this.name = name;
        this.capacity = capacity;
        this.occupied = 0;
    }

    //initial occupancy for people already parked
    public ParkingZone(String name, int capacity, int initialOccupancy) {
        if(initialOccupancy < 0 || initialOccupancy > capacity) {
            throw new IllegalArgumentException(name + " must be between 0 and " + capacity);
        }
        this.name = name;
        this.capacity = capacity;
        this.initialOccupancy = initialOccupancy;
        this.occupied = initialOccupancy;
    }

    public abstract boolean canPark(Driver driver, Vehicle vehicle);

    public boolean hasFreeSlot() {
        return occupied < capacity;
    }

    //synchronized so not one of 2 functions may overlap in runtime
    public synchronized boolean park() {
        if (hasFreeSlot()) {
            occupied++;
            return true;
        }
        return false;
    }

    public synchronized void release() {
        if(occupied > 0) {
            occupied--;
        }
    }

    public String getName() {
        return name;
    }

    public int getCapacity() {
        return capacity;
    }

    public int getOccupied() {
        return occupied;
    }

    public int getInitialOccupancy() {
        return initialOccupancy;
    }

}