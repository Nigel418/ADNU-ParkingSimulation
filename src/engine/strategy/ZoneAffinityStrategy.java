package engine.strategy;

import model.Gate;
import model.ParkingZone;
import java.util.List;
import java.util.Map;
import java.util.Random;

public class ZoneAffinityStrategy implements ExitGateStrategy {
    private Map<String, double[]> zoneAffinityMap;
    private List<Gate> gates;
    private Random rng;
    
    public ZoneAffinityStrategy(Map<String, double[]> zoneAffinityMap, List<Gate> gates, Random rng) {
        this.zoneAffinityMap = zoneAffinityMap;
        this.gates = gates;
        this.rng = rng;
    }

    @Override 
    public Gate chooseGate(ParkingZone zone) {
        double[] probabilities = zoneAffinityMap.get(zone.getName());
        if (probabilities == null) {
            throw new IllegalStateException("No exit gate affinity defined for zone: " + zone.getName());
        }
        double r = rng.nextDouble();
        double cumulative = 0.0;
        for(int i=0;i< probabilities.length; i++) {
            cumulative += probabilities[i]; 
                if (r <=cumulative) {
                    return gates.get(i);
                }
            }
            return gates.get(gates.size()-1);
    }
}