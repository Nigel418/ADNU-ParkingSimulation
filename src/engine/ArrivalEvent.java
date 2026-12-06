package engine;
import model.Vehicle;
import model.Gate;
import model.Direction;
import model.Lane;
import engine.strategy.EntryGateStrategy;

public class ArrivalEvent extends Event{
    private Vehicle vehicle;
    
    public ArrivalEvent(double time, Vehicle vehicle){
        super(time);
        this.vehicle = vehicle;
    }

    @Override
    public void process(Simulation simulation) {
        EntryGateStrategy entryGateStrategy = simulation.getEntryGateStrategy();
        
       if (entryGateStrategy == null){
        throw new IllegalStateException("EntryGateStrategy is not set in the Simulation.");
       }
       Gate selectedGate = entryGateStrategy.chooseGate(vehicle);

         if (selectedGate == null || selectedGate.canEnter() == false) {
            throw new IllegalStateException("No available gate for vehicle to enter.");
         }

         Lane entryLane = selectedGate.getLane(Direction.ENTRY);
         
         if (entryLane == null) {
            throw new IllegalStateException("Selected gate does not have an entry lane.");
         }

         entryLane.enqueue(vehicle);

         if (!entryLane.isBusy()) {
            entryLane.startService();

            double completionTime = simulation.now() + vehicle.inspectionTime();
            simulation.schedule(
                new ServiceEndEvent(completionTime, vehicle, entryLane)
            );
         }
    }
}