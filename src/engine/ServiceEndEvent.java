package engine;
import model.Vehicle;
import model.Direction;
import model.Lane; // handling lane queueing and inspection time
import model.ParkingZone;
import engine.strategy.StandardZoneSelectionStrategy;
import engine.strategy.ZoneSelectionStrategy;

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
        double currentTime = simulation.now();
        StatisticsCollector stats = simulation.getStats();

        //Handles entry and exit
        if(lane.getDirection() == Direction.ENTRY) {
            //zone selection strategy
            ZoneSelectionStrategy zoneStrategy = new StandardZoneSelectionStrategy();
            ParkingZone selectedZone = zoneStrategy.selectZone(vehicle.getDriver(), vehicle, simulation.getZones());

            if (selectedZone != null && selectedZone.hasFreeSlot()) {
                //found spot with free spot: park through Simulation so occupancy stats are updated
                if (simulation.parkVehicle(vehicle, selectedZone)) {
                    stats.recordParkedImmediately(vehicle, currentTime);
                } else {
                    simulation.addToWaitingPool(vehicle);
                }
            } else {
                simulation.addToWaitingPool(vehicle);
            }

        } else if (lane.getDirection() == Direction.EXIT) {
            stats.recordDeparture(vehicle, currentTime);
        }

        simulation.completeService(lane);
    }

    public Vehicle getVehicle() {
        return vehicle;
    }

    public Lane getLane() {
        return lane;
    }
}