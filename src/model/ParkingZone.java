package model;

public abstract class ParkingZone {
    protected String name;
    protected int capacity;
    protected int occupied;

    public ParkingZone(String name, int capacity) {
        this.name = name;
        this.capacity = capacity;
        this.occupied = 0;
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

}