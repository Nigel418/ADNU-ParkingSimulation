package engine.strategy;

import model.Gate; 
import model.Vehicle;

public interface EntryGateStrategy {
    Gate chooseGate(Vehicle vehicle);
}
