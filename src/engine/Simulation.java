package engine;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Deque;
import java.util.List;
import java.util.PriorityQueue;
import java.util.Random;

import model.Direction;
import model.FacultyDriver;
import model.FacultyZone;
import model.Gate;
import model.Lane;
import model.Car;
import model.Motorcycle;
import model.MotorcycleZone;
import model.ParkingZone;
import model.StudentDriver;
import model.Vehicle;
import model.VehicleType;
import engine.strategy.EntryGateStrategy;
import engine.strategy.ExitGateStrategy;
import engine.strategy.ZoneSelectionStrategy;

public class Simulation {
    private int vehicleIdCounter = 1;
    private double clock;
    private double windowEnd;
    private long eventSequence = 0;
    private PriorityQueue<Event> events;
    private List<Gate> gates;
    private List<ParkingZone> zones;
    private SimulationConfig config;
    private StatisticsCollector stats;
    private EntryGateStrategy entryGateStrategy;
    private ExitGateStrategy exitGateStrategy;
    private ZoneSelectionStrategy zoneSelectionStrategy;
    private Deque<Vehicle> waitingPool = new ArrayDeque<>(); // longest Waiter First

    //ALL RANDOM STREAMS from ONE master seed as scenario changes only when gate strategy changes
    private Random rng; // arrival times
    private Random attributeRng; // vehicle type + driver type
    private Random dwellRng; // dwell times
    private Random patienceRng; // patience of each driver
    private Random inspectionRng; // inspection-time variation
    private Random entryGateRng; // used by the entry gate strategy
    private Random exitGateRng; // exit gate strategy
    
    public Simulation(List<Gate> gates, List<ParkingZone> zones, Random rng, long seed, SimulationConfig config, StatisticsCollector stats) {
        this.clock = 0.0;
        this.events = new PriorityQueue<>();
        this.gates = gates;
        this.zones = zones;
        this.config = config;
        this.stats = stats;

        Random master = new Random(config.getSeed());
        this.rng = new Random(master.nextLong());
        this.attributeRng = new Random(master.nextLong());
        this.dwellRng = new Random(master.nextLong());
        this.patienceRng = new Random(master.nextLong());
        this.inspectionRng = new Random(master.nextLong());
        this.entryGateRng = new Random(master.nextLong());
        this.exitGateRng = new Random(master.nextLong());

        //exit lane use configured exit service time, no inspection
        double exitTime = config.getDouble("exitServiceTime");
        for(Gate gate : gates) {
            for(Lane lane : gate.getLanes()) {
                if(lane.getDirection() == Direction.EXIT) {
                    lane.serviceTimes(VehicleType.CAR.name(), exitTime);
                    lane.serviceTimes(VehicleType.MOTORCYCLE.name(), exitTime);
                }
            }
        }
    }

    public void run(double simulationDuration) {
        this.windowEnd = simulationDuration;
        stats.setWindowEnd(windowEnd);
        for (Gate gate : gates) {
            for (Lane lane : gate.getLanes()) {
                lane.setObservationEnd(windowEnd);
                stats.registerLane(lane);
            }
        }

        seedInitialVehicles();
        scheduleNextarrival(0.0);

        boolean snapshotTaken = false;

        //STOPPED HERE
        while(!events.isEmpty()) {
            Event currentEvent = events.poll();

            if(currentEvent.getTime() > windowEnd) {
                //the system state rn is the state at the end of te window
                if(!snapshotTaken) {
                    stats.takeWindowEndSnapshot(zones, gates, waitingPool.size());
                    snapshotTaken = true;
                }

                if(!(currentEvent instanceof ServiceEndEvent)) {
                    continue;
                }
            }

        //advance simulation clock to current events
            clock = currentEvent.getTime();
            stats.record(currentEvent);
            currentEvent.process(this); // 'this' calls upon itself
        }

    }

    public void addToWaitingPool(Vehicle vehicle) {
        waitingPool.add(vehicle); //adding to back    

        double patienceSeconds = 480 + (rng.nextDouble() * 120);
        double expiryTime = now() + patienceSeconds;

        schedule(new PatienceExpiryEvent(expiryTime, vehicle));
    }

    public void removeFromWaitingPool(Vehicle vehicle) {
        waitingPool.remove(vehicle);
    }

    public List<Vehicle> getWaitingPool() {
        return waitingPool;
    }

    public void notifySlotAvailable(ParkingZone parkingZone) {
        for(Vehicle vehicle : new ArrayList<>(waitingPool)) {
            if (parkingZone.hasFreeSlot() && parkingZone.canPark(vehicle.getDriver(), vehicle)) {
                waitingPool.remove(vehicle); // remove from waiting pool
                vehicle.setParked(true); //mark as parked
                parkingZone.park(); // take slot

                double dwellTime = vehicle.getDwellTime();
                schedule(new DepartureEvent(now() + dwellTime, vehicle, parkingZone));

                break;
            }
        }
    }

    public void setEntryGateStrategy(EntryGateStrategy entryGateStrategy) {
        this.entryGateStrategy = entryGateStrategy;
    }

    public void setExitGateStrategy(ExitGateStrategy exitGateStrategy) {
        this.exitGateStrategy = exitGateStrategy;
    }

    public void setZoneSelectionStrategy(ZoneSelectionStrategy strategy){
        this.zoneSelectionStrategy = strategy;
    }

    public ZoneSelectionStrategy getZoneSelectionStrategy() {
        return zoneSelectionStrategy;
    }


    public void schedule(Event event) {
        events.offer(event);
    }

    public double now(){
        return clock;
    }

    public int getNextVehicleId() {
    return vehicleIdCounter++;
    }

    public Random getRNG() {
        return rng;
    }

    public StatisticsCollector getStats() {
        return stats;
    }

    public List<Gate> getGates() {
        return gates;
    }

    public List<ParkingZone> getZones() {
        return zones;
    }

    public EntryGateStrategy getEntryGateStrategy() {
        return entryGateStrategy;
    }

    public ExitGateStrategy getExitGateStrategy() {
        return exitGateStrategy;
    }

}