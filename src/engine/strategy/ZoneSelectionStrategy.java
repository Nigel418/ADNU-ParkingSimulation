package engine.strategy;

import model.ParkingZone;
import model.Driver;
import model.Vehicle;

public interface ZoneSelectionStrategy {
    ParkingZone selectZone(Driver driver, Vehicle vehicle);
}