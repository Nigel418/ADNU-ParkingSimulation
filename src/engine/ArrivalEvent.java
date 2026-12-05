package engine;
import model.Vehicle;

public class ArrivalEvent extends Event{
    private Vehicle vehicle;
    
    public ArrivalEvent(double time, Vehicle vehicle){
        super(time);
        this.vehicle = vehicle;
    }

    @Override
    public void process(Simulation simulation) {
        // placeholder for strategies to handle arrival events
    }


}