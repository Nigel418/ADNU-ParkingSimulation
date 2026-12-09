package engine.strategy;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import model.Gate;
import model.Vehicle;

//essentiallu it weighs gates 1 and 2 with both being labeled 0 and 1 respectively

public class WeightedSplitStrategy implements EntryGateStrategy {
    private List<Gate> entryGates = new ArrayList<>();
    private double gate1Probability; //using affinity table
    private Random rng;


    public WeightedSplitStrategy(List<Gate> gates, double gate1Probability, Random rng) {
        for (Gate gate : gates) {
            if (gate.canEnter()) {
                entryGates.add(gate);
            }
        }
        this.gate1Probability = gate1Probability;
        this.rng = rng;
    }

    @Override 
    public Gate chooseGate(Vehicle vehicle) {
        double roll = rng.nextDouble();
        if(roll < gate1Probability || entryGates.size() == 1) {
            return entryGates.get(0);
        } 
        return entryGates.get(1);
    }
}