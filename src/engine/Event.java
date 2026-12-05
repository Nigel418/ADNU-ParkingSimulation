package engine;

public abstract class Event {
    private double time;

    public Event(double time) {
        this.time = time;
    }

    public void process(Simulation simulation) {
        
    }
    
}