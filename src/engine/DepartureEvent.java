package engine;
import model.Vehicle;
import model.ParkingZone;
import model.Gate;
import engine.strategy.ExitGateStrategy;
import model.Lane;
import model.Direction;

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
        double currentTime = simulation.now();

        //remove parking slot from zone
        parkingZone.release();

        simulation.notifySlotAvailable(parkingZone);

        //Use gate affinity to choose a gate
        ExitGateStrategy exitStrategy = simulation.getExitGateStrategy();
        Gate exitGate = exitStrategy.chooseGate(parkingZone);

        //vehicle to exit lane
        Lane exitLane = exitGate.getLane(Direction.EXIT);

        if (!exitLane.isBusy()) {
            exitLane.setBusy(true);
            // Exit time is 5 seconds
            double exitServiceDuration = 5.0;
            simulation.schedule(new ServiceEndEvent(currentTime + exitServiceDuration, vehicle, exitLane));

        } else {
            exitLane.enqueue(vehicle);
        }
    }

}