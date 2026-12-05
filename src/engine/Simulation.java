package engine;

public class Simulation {
    private double clock;
    private PriorityQueue<Event> eventQueue;
    private List<Gate> gates;
    private List<ParkingZone> zones;
    private Random rng;

    public Simulation(List<Gate> gates, List<ParkingZone> zones, Random rng) {
        this.clock = 0.0;
        this.eventQueue = new PriorityQueue<>();
        this.gates = gates;
        this.zones = zones;
        this.rng = rng;
    }

    public void run() {
        
    }

    public Event schedule( ) {
       
    }

    public double now(){

    }
}