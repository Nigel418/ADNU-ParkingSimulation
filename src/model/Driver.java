package model;
import java.util.List;

public abstract class Driver {
    protected DriverType type;

    public Driver(DriverType type) {
        this.type = type;
    }

    public DriverType getType() {
        return type;
    }

    public abstract List<String> zoneOrder();
}