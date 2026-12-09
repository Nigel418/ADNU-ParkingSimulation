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
        Gate best = null;
        int minLoad = Integer.MAX_VALUE; 

        for (Gate gate : gates) {
            if(!gate.canEnter()) {
                continue;
            }
            Lane entryLane = gate.getLane(Direction.ENTRY);
            // load = waiting vehicles + the one in the booth.
            // Compared waiting line in idle gate and busy but empty line gate
            int load = entryLane.getLoad();
            if (load < minLoad) {
                if (load < minLoad) {
                    minLoad = load;
                    best = gate;
                }
            }
        }
        return best;
    }
}