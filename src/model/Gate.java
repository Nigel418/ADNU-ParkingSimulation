package model;

import java.util.List;
import java.util.ArrayList;

public abstract class Gate {
    protected int id;
    protected List<Lane> lanes;

    public Gate(int id) {
        this.id = id;
        this.lanes = new ArrayList<>();
    }

    public void addLane(Lane lane) {
        this.lanes.add(lane);
    }

    public abstract boolean canEnter();

    public abstract boolean canExit();

    public Lane getLane(Direction direction) {
        for(Lane lane : lanes) {
            if(lane.getDirection() == direction) {
                return lane;
            }
        }
        return null;
    }

    public int getID() {
        return id;
    }

    public List<Lane> getLanes() {
        return lanes;
    }
}