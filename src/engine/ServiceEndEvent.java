package engine;
import model.Vehicle;
import model.Lane; // handling lane queueing and inspection time

public class ServiceEndEvent extends Event{
    private Vehicle vehicle;
    private Lane lane;

    public ServiceEndEvent(double time, Vehicle vehicle, Lane lane){
        super(time);
        this.vehicle = vehicle;
        this.lane = lane;
    }

    @Override
    public void process(Simulation simulation) {
        // placeholder for strategies to handle service end events
    }

    
}