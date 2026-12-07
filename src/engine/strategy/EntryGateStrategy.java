package engine.strategy;

import model.Gate; 
import model.Vehicle;
import java.util.List;

public interface EntryGateStrategy {
    Gate chooseGate(Vehicle vehicle, List<Gate> gates);
}
