package model;

import java.util.List;
import java.util.Arrays;

public class GuestDriver extends Driver {
    public GuestDriver() {
        super(DriverType.GUEST);
    }

    @Override 
    public List<String> zoneOrder() {
        return Arrays.asList("Coco Cafe", "Alingal Building (Front)");
    }
}
