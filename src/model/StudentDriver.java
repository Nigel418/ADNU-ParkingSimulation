package model;

import java.util.Arrays;
import java.util.List;

public class StudentDriver extends Driver {
    public StudentDriver() {
        super(DriverType.STUDENT);
    }

    @Override 
    public List<String> zoneOrder() {
        return Arrays.asList(ParkingZone.COCO_CAFE, ParkingZone.ALINGAL_FRONT);
    }
}
