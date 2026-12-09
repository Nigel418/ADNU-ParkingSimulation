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
    private long eventSequence = 0; // later at schedule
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
        scheduleNextArrival(0.0);

        boolean snapshotTaken = false;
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

        if(!snapshotTaken) {
            stats.takeWindowEndSnapshot(zones, gates, waitingPool.size());
        }
    }

    // Poisson process: -ln(1-U)/rate
    public void scheduleNextArrival(double from) {
        double ratePerSecond = config.getDouble("arrivalRatePerHour") / 3600.0;
        double gap = -Math.log(1.0 - rng.nextDouble()) / ratePerSecond;
        double next = from + gap;
        if (next < windowEnd) {
            schedule(new ArrivalEvent(next));
        }
    }

    public double sampleDwellTime() {
        double d = config.getDouble("dwellMean") + config.getDouble("dwellSd") * dwellRng.nextGaussian();
        return Math.max(config.getDouble("dwellMin"), d);
    }

    public double samplePatience() {
        double min = config.getDouble("patienceMin");
        double max = config.getDouble("patienceMax");
        return min + patienceRng.nextDouble() * (max - min);
    }

    public double sampleInspectionFactor() {
        double spread = config.getDouble("inspectionSpread");
        return 1.0 - spread + 2.0 * spread * inspectionRng.nextDouble();
    }

    //Vehicles already parked when rush begins
    private void seedInitialVehicles() {
        for (ParkingZone zone : zones) {
            stats.initOccupancy(zone.getName(), zone.getOccupied(), zone instanceof MotorcycleZone ? -1 : zone.getCapacity());
            for (int i = 0; i < zone.getInitialOccupancy(); i++) {
                double dwell = sampleDwellTime();
                Vehicle vehicle;
                if (zone instanceof MotorcycleZone) {
                    vehicle = new Motorcycle(getNextVehicleId(), -1.0, new StudentDriver(), dwell);
                } else if (zone instanceof FacultyZone) {
                    vehicle = new Car(getNextVehicleId(), -1.0, new FacultyDriver(), dwell);
                } else {
                    vehicle = new Car(getNextVehicleId(), -1.0, new StudentDriver(), dwell);
                }
                vehicle.setParked(true);
                schedule(new DepartureEvent(dwell, vehicle, zone));
            }
        }
    }

    //gate lanes (used by arrivals and departure)

    public void sendToLane(Lane lane, Vehicle vehicle) {
        vehicle.setLaneEntryTimee(now());
        if (lane.getDirection() == Direction.ENTRY) {
            stats.recordQueueSample(lane.getQueueSize()); // queue length seen by an arriving vehicle
        }
        if (!lane.isBusy()) {
            lane.startService(now());
            stats.recordLaneWait(lane, 0.0);
            schedule(new ServiceEndEvent(now() + lane.serviceTimeFor(vehicle), vehicle, lane));
        } else {
            lane.enqueue(vehicle, now());
        }
    }

    // Vehicle booth is done, pull to next one

    public void completeService(Lane lane) {
        Vehicle next = lane.endService(now());
        if (next != null) {
            stats.recordLaneWait(lane, now() - next.getLaneEntryTime());
            schedule(new ServiceEndEvent(now() + lane.serviceTimeFor(next), next, lane));
        }
    }

    //Parking

    public boolean parkVehicle(Vehicle vehicle, ParkingZone zone) {
        if (!zone.park()) {
            return false;
        }
        vehicle.setParked(true);
        stats.updateOccupancy(zone.getName(), zone.getOccupied(), now());
        schedule(new DepartureEvent(now() + vehicle.getDwellTime(), vehicle, zone));
        return true;
    }

    public void releaseSlot(ParkingZone zone, Vehicle vehicle) {
        zone.release();
        vehicle.setParked(false);
        stats.updateOccupancy(zone.getName(), zone.getOccupied(), now());
    }

    public void addToWaitingPool(Vehicle vehicle) {
        waitingPool.addLast(vehicle); // adding to back
        vehicle.setWaitingSince(now());
        // patience was drawn when the vehicle was created, so it is the same in every scenario
        schedule(new PatienceExpiryEvent(now() + vehicle.getPatience(), vehicle));
    }

    public boolean removeFromWaitingPool(Vehicle vehicle) {
        return waitingPool.remove(vehicle);
    }

    public Collection<Vehicle> getWaitingPool() {
        return waitingPool;
    }

    public void notifySlotAvailable(ParkingZone parkingZone) {
        for(Vehicle vehicle : new ArrayList<>(waitingPool)) {
            if (parkingZone.hasFreeSlot() && parkingZone.canPark(vehicle.getDriver(), vehicle)) {
                waitingPool.remove(vehicle); // remove from waiting pool
                stats.recordParkedAfterWait(now() - vehicle.getWaitingSince());
                parkVehicle(vehicle, parkingZone);
                return;
            }
        }
    }
    
    //Strategy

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
        event.setSequence(eventSequence++);
        events.offer(event);
    }

    public double now(){
        return clock;
    }

    public double getWindowEnd() {
        return windowEnd;
    }

    public int getNextVehicleId() {
    return vehicleIdCounter++;
    }

    public SimulationConfig getConfig() {
        return config;
    }

    public Random getRNG() {
        return rng;
    }

    public Random getAttributeRNG() {
        return attributeRng;
    }

    public Random getEntryGateRNG() {
        return entryGateRng;
    }

    public Random getExitGateRNG() {
        return exitGateRng;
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