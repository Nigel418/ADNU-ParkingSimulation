package model;

import java.util.Arrays;
import java.util.List;

public class FacultyDriver extends Driver {
    public FacultyDriver() {
        super(DriverType.FACULTY);
    }

    @Override 
    public List<String> zoneOrder() {
        return Arrays.asList("Alingal Building (Back)", "Alingal Building (Back)", "Alingal Building (Front)", "Belardo Building", "Tennis Court");
    }
}