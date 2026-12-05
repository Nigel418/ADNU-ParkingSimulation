package engine;

 public abstract class Event implements Comparable<Event> {
    protected double time;

    public Event(double time) {
        this.time = time;
    }

    @Override
    public int compareTo(Event other) {
        return Double.compare(this.time, other.time);
    }

    public abstract void process(Simulation simulation);
    
    public double getTime() {
        return time;
    }
}