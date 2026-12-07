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

    /*
     * Standard implementation of ZoneSelectionStrategy based on campus parking rules:
     * - Faculty drivers try faculty zones first, then general zones.
     * - Student and Guest drivers try general zones only.
     * - Motorcycles use motorcycle zones.
     * - The first eligible zone with a free slot is selected.
     */

    public DefaultZoneSelectionStrategy(List<ParkingZone> zones) {
        this.zones = zones;
    }
    @Override 
    public ParkingZone selectZone(Driver driver, Vehicle vehicle, List<ParkingZone> allZones) {
        for(String preferredZoneName : driver.zoneOrder()) {
            for  (ParkingZone zone : zones) {
                if(zone.getName().equals(preferredZoneName) && zone.canPark(driver, vehicle) && zone.hasFreeSlot()) {
                    return zone;
                }
            }
        }
            
        return null; //if there is no slot available
    }
}