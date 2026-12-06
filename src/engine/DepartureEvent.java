package engine;
import model.Vehicle;
import model.ParkingZone;

public class DepartureEvent extends Event{
    private Vehicle vehicle;
    private ParkingZone parkingZone;
    public DepartureEvent(double time, Vehicle vehicle, ParkingZone parkingZone){
        super(time);
        this.vehicle = vehicle;
        this.parkingZone = parkingZone;
    }

    @Override
    public void process(Simulation simulation) {
        // placeholder for handling vehicles leaving, such as freeing up parking slots and updating statistics
    }

}