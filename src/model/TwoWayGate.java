package model;

import java.util.ArrayList;

public class TwoWayGate extends Gate {
    public TwoWayGate(int id) {
        super(id);
        this.lanes = new ArrayList<>();
        this.lanes.add(new Lane(1, Direction.ENTRY));
        this.lanes.add(new Lane(2, Direction.EXIT));
    }

    @Override 
    public boolean canEnter() {
        return true;
    }

    @Override 
    public boolean canExit() {
        return true;
    }
}