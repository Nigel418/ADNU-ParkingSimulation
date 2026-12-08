package model;

import java.util.ArrayList;

public class ExitOnlyGate extends Gate {
    public ExitOnlyGate(int id) {
        super(id);

        this.lanes = new ArrayList<>();
        this.lanes.add(new Lane(id * 10 + 2, id, Direction.EXIT));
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
