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
        if(vehicle.isParked()) {
            return;
        }

        //REMOVE FROM WAITING POOL TO BE ADDED

        StatisticsCollector stats = simulation.getStats();
        if(stats != null) {
            stats.addOverflow();
        }

    }

    
}