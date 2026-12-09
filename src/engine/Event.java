package engine;

public abstract class Event implements Comparable<Event> {
    protected double time;
    private long sequence; //this will be assigned by Simulation.schedule, breaks ties first-scheduled-first-processed

    public Event(double time) {
        this.time = time;
    }

    @Override
    public int compareTo(Event other) {
        int byTime = Double.compare(this.time, other.time);
        if (byTime != 0) {
            return byTime;
        }
        return Long.compare(this.sequence, other.sequence);
    }

    void setSequence(long sequence) {
        this.sequence = sequence;
    }

    public abstract void process(Simulation simulation);
    
    public double getTime() {
        return time;
    }
}