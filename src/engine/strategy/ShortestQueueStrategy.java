package engine.strategy;

import java.util.List;

import model.Direction;
import model.Gate;
import model.Vehicle;
import model.Lane;

//determines the gate to pick by shortest queue

public class ShortestQueueStrategy implements EntryGateStrategy {
    private List<Gate> gates;
    public ShortestQueueStrategy(List<Gate> gates) {
        this.gates = gates;
    }

    @Override 
    public Gate chooseGate(Vehicle vehicle) {
        Gate shortestGate = gates.get(0); // assume gate 1
        int minQueueSize = shortestGate.getLane(Direction.ENTRY).getQueueSize(); //checking for shortest queue size

        for (Gate gate : gates) {
            Lane entryLane = gate.getLane(Direction.ENTRY);
            if(entryLane != null && entryLane.getQueueSize() < minQueueSize) {
                minQueueSize = entryLane.getQueueSize();
                shortestGate = gate;
            }
        }
        return shortestGate;
    }
}