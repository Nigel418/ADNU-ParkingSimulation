package engine.strategy;

import java.util.List;

import model.Driver;
import model.FacultyDriver;
import model.Motorcycle;
import model.MotorcycleZone;
import model.GeneralZone;
import model.ParkingZone;
import model.Vehicle;

public class DefaultZoneSelectionStrategy implements ZoneSelectionStrategy {

    private List<ParkingZone> zones;

    public DefaultZoneSelectionStrategy(List<ParkingZone> zones) {
        this.zones = zones;
    }
    @Override 
    public ParkingZone selectZone(Driver driver, Vehicle vehicle){
        return null;
    }
}