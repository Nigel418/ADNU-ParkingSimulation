package engine;
import java.util.ArrayList;
import java.util.List;
import java.util.PriorityQueue;
import java.util.Random;
import model.Gate;
import model.ParkingZone;
import model.Vehicle;
import engine.strategy.EntryGateStrategy;
import engine.strategy.ExitGateStrategy;
import engine.strategy.ZoneSelectionStrategy;

public class Simulation {
    private int vehicleIdCounter = 1;
    private double clock;
    private PriorityQueue<Event> events;
    private List<Gate> gates;
    private List<ParkingZone> zones;
    private Random rng;
    private StatisticsCollector stats;
    private EntryGateStrategy entryGateStrategy;
    private ExitGateStrategy exitGateStrategy;
    private ZoneSelectionStrategy zoneSelectionStrategy;
    private List<Vehicle> waitingPool = new ArrayList<>();
    
    public Simulation(List<Gate> gates, List<ParkingZone> zones, Random rng, long seed, StatisticsCollector stats) {
        this.clock = 0.0;
        this.events = new PriorityQueue<>();
        this.gates = gates;
        this.zones = zones;
        this.rng = new Random(seed);
        this.stats = stats;

        this.events.offer(new ArrivalEvent(0.0));
    }

    public void run(double simulationDuration) {
        
        //ArrivalEvent starts at 0.0
        while(!events.isEmpty()) {
            Event currentEvent = events.poll();

            if(currentEvent.getTime() > simulationDuration) {
                break;
            }

        //advance simulation clock to current events
            clock = currentEvent.getTime();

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