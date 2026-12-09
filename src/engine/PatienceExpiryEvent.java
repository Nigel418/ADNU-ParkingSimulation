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
        //Already gets slot while waiting ->expiry is then ignored
        if(vehicle.isParked()) {
            return;
        }

        //counts overflow if the car was still waiting
        if (simulation.removeFromWaitingPool(vehicle)) {
            simulation.getStats().addOverflow();
        }

    }

    
}