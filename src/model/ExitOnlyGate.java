package model;

public class ExitOnlyGate extends Gate {
    public ExitOnlyGate(int id) {
        super(id);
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
