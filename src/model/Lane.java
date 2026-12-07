package model;

import java.util.HashMap;
import java.util.LinkedList; //makes the creation of linked lists simple
import java.util.Map;
import java.util.Queue;

public class Lane {
    private int id; //from Vehicle
    private Direction direction;
    private Queue<Vehicle> queue;
    private boolean busy;
    private Map<String, Double> serviceTimes; //server processing time

    public Lane(int id, Direction direction) {
        this.id = id;
        this.direction = direction;
        this.queue = new LinkedList<>();
        this.busy = false;
        this.serviceTimes = new HashMap<>();
    }

    public void enqueue(Vehicle vehicle) {
        queue.offer(vehicle); //adds vehicle in queue
    }

    public void setBusy(boolean busy) {
        this.busy = busy;
    }

    public synchronized void startService() {
        if(!busy && !queue.isEmpty()) {
            busy = true;
        }
    }

    public synchronized Vehicle endService() {
        if(busy && !queue.isEmpty()) {
            Vehicle servedVehicle = queue.poll(); //retrieves and removes front head\
            busy = !queue.isEmpty();
            return servedVehicle;
        }
        busy = false;
        return null; 
    }

    public boolean isBusy() {
        return busy;
    }

    public int getQueueSize() {
        return queue.size();
    }

    public Direction getDirection() {
        return direction;
    }

    public Map<String, Double> getServiceTimes() {
        return serviceTimes;
    }

    public int getID() {
        return id;
    }

    public void serviceTimes(String vehicleType, double time) {
        serviceTimes.put(vehicleType, time);
    }
}