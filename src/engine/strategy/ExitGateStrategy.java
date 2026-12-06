package engine.strategy;

import model.Gate;
import model.ParkingZone;

public interface ExitGateStrategy {
    Gate chooseGate(ParkingZone zone);
}