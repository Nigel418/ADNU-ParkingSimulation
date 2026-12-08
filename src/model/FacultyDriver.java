package model;

import java.util.Arrays;
import java.util.List;

public class FacultyDriver extends Driver {
    public FacultyDriver() {
        super(DriverType.FACULTY);
    }

    @Override 
    public List<String> zoneOrder() {
        return Arrays.asList(ParkingZone.ALINGAL_BACK, ParkingZone.ALINGAL_FRONT_FACULTY, ParkingZone.BELARDO, ParkingZone.TENNIS_COURT, ParkingZone. ALINGAL_FRONT, ParkingZone.COCO_CAFE);
    }
}