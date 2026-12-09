package engine.strategy;

import model.ParkingZone;
import model.Driver;
import model.Vehicle;
import java.util.List;


public class StandardZoneSelectionStrategy implements ZoneSelectionStrategy {

    /*
    - Faculty drivers try faculty zones then general
    - Student and Guest drivers try general zones
    - Motorcycle use motorcycle zone
    - first zone with free slot is selected
    */
    
    @Override 
    public ParkingZone selectZone(Driver driver, Vehicle vehicle, List<ParkingZone> availableZones) {
        List<String> preferredZones = driver.zoneOrder();
        //checking zone in the order preferred by driver
        for(String zoneName : preferredZones) {
            for(ParkingZone zone : availableZones)
            if(zone.getName().equals(zoneName) && zone.canPark(driver, vehicle) && zone.hasFreeSlot()) {
                return zone;
            }
        }
        for(ParkingZone zone : availableZones) {
            if (zone.canPark(driver,vehicle) && zone.hasFreeSlot()) {
                return zone;
            }
        }
        return null;
    }
}
