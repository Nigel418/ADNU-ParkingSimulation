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

        //Handles entry and exit
        if(lane.getDirection() == Direction.ENTRY) {
            //zone selection strategy
            ZoneSelectionStrategy zoneStrategy = new StandardZoneSelectionStrategy();
            ParkingZone selectedZone = zoneStrategy.selectZone(vehicle.getDriver(), vehicle, simulation.getZones());

            if (selectedZone != null && selectedZone.hasFreeSlot()) {
                //found spot with free spot
                selectedZone.park();
                vehicle.setParked(true);

                //Schedule Departure after dwell
                double dwellTime = vehicle.getDwellTime();
                simulation.schedule(new DepartureEvent(currentTime + dwellTime, vehicle, selectedZone));
            } else {
                simulation.addToWaitingPool(vehicle);
            }

        } else if (lane.getDirection() == Direction.EXIT) {
            StatisticsCollector stats = simulation.getStats();
            if(stats != null) {
                stats.recordDeparture(vehicle, currentTime);
            }
        }

        // updates busy status and polls the next vehicle
        Vehicle nextVehicle = lane.endService();

        if(nextVehicle != null) {
            double serviceDuration = nextVehicle.inspectionTime();
            double nextServiceEndTime = currentTime + serviceDuration;
            simulation.schedule(new ServiceEndEvent(nextServiceEndTime, nextVehicle, lane));
        }
    }

    public Vehicle getVehicle() {
        return vehicle;
    }

    public Lane getLane() {
        return lane;
    }
}