package model;

import java.util.ArrayList;

public class ExitOnlyGate extends Gate {
    public ExitOnlyGate(int id) {
        super(id);

        this.lanes = new ArrayList<>();
        this.lanes.add(new Lane(3, Direction.EXIT));
    }

    @Override 
    public boolean canEnter() {
        return false;
    }

    @Override 
    public boolean canExit() {
        return true;
    }
}
