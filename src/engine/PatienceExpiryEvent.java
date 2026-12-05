package engine;
import model.Vehicle;

public class PatienceExpiryEvent extends Event{
    private Vehicle vehicle;
    public PatienceExpiryEvent(double time, Vehicle vehicle){
        super(time);
        this.vehicle = vehicle;
    }

    @Override
    public void process(Simulation simulation) {
        // placeholder for determining overflow and slot selection
    }

    
}