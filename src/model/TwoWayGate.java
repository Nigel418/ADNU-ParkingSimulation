package model;

public class TwoWayGate extends Gate {
    public TwoWayGate(int id) {
        super(id);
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