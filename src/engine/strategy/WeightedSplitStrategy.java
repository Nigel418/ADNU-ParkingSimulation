package engine.strategy;

import java.util.List;
import java.util.Random;

import model.Gate;
import model.Vehicle;

//essentiallu it weighs gates 1 and 2 with both being labeled 0 and 1 respectively

public class WeightedSplitStrategy implements EntryGateStrategy {
    private List<Gate> gates;
    private double gate1Probability; //using affinity table
    private Random rng;


    public WeightedSplitStrategy(List<Gate> gates, double gate1Probability, Random rng) {
        this.gates = gates;
        this.gate1Probability = gate1Probability;
        this.rng = rng;
    }

    @Override 
    public Gate chooseGate(Vehicle vehicle) {
        double roll = rng.nextDouble();
        if(roll < gate1Probability && gates.size() > 0) {
            return gates.get(0);
        } else if (gates.size() > 1) {
            return gates.get(1);
        }
        return gates.get(0);
    }
}