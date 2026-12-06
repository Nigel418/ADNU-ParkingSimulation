package engine.strategy;

import model.Gate;
import model.ParkingZone;
import java.util.List;
import java.util.Random; // .nextInt() 

public class UniformStrategy implements ExitGateStrategy {
    private List<Gate> gates;
    private Random rng;

    public UniformStrategy(List<Gate> gates, Random rng) {
        this.gates = gates;
        this.rng = rng;
    }

    @Override 
    public Gate chooseGate(ParkingZone zone) {
        return gates.get(rng.nextInt(gates.size()));
    }
}


