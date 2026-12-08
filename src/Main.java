import engine.Simulation;
import engine.StatisticsCollector;
import engine.strategy.WeightedSplitStrategy;
import engine.strategy.ZoneAffinityStrategy;
import engine.strategy.StandardZoneSelectionStrategy;

import model.Gate;
import model.ParkingZone;
import model.TwoWayGate;
import model.ExitOnlyGate;
import model.GeneralZone;
import model.MotorcycleZone;
import model.FacultyZone;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Random;
import java.util.Map;



public class Main {
    public static void main(String[] args) {
        System.out.println("ADNU Campus Parking Lot and Mobility Simulator");

        //Initalizing gates
        List<Gate> gates = new ArrayList<>();
        gates.add(new TwoWayGate(1));
        gates.add(new TwoWayGate(2));
        gates.add(new ExitOnlyGate(3));

        //initialize parking zones
        List<ParkingZone> zones = new ArrayList<>();
        zones.add(new FacultyZone("AlingalBack", 32));
        zones.add(new FacultyZone("Belardo", 21));
        zones.add(new FacultyZone("Tennis Court", 9));
        zones.add(new GeneralZone("CocoCafe", 50));
        zones.add(new GeneralZone("AlingalFrontandSoccer", 50));
        zones.add(new MotorcycleZone("Dolan", 500));
        zones.add(new MotorcycleZone("Adriatico", 500));

        //Stats
        StatisticsCollector stats = new StatisticsCollector();

        //Simulation Engine
        long seed = 42L;
        Random rng = new Random(seed);
        Simulation simulation = new Simulation(gates, zones, rng, seed, stats);

        //Zone Affinity Map (Gate 1,2 and 3 respectively)
        Map<String, double[]> zoneAffinityMap = new HashMap<>();
        zoneAffinityMap.put("Belardo", new double[]{0.15, 0.70, 0.15});
        zoneAffinityMap.put("Dolan", new double[]{0.15, 0.70, 0.15});
        zoneAffinityMap.put("AlingalFrontandSoccer", new double[]{0.35, 0.05, 0.60});
        zoneAffinityMap.put("AlingalBack", new double[]{0.45, 0.05, 0.50});
        zoneAffinityMap.put("TennisCourt", new double[]{0.45, 0.10, 0.45});
        zoneAffinityMap.put("CocoCafe", new double[]{0.60, 0.05, 0.35});
        zoneAffinityMap.put("Adriatico", new double[]{0.50, 0.25, 0.25}); //default values

        //Strategies 
        simulation.setEntryGateStrategy(new WeightedSplitStrategy(gates, 0.75, rng));
        simulation.setExitGateStrategy(new ZoneAffinityStrategy(zoneAffinityMap, gates, rng));
        simulation.setZoneSelectionStrategy(new StandardZoneSelectionStrategy());

        //Running time of simulation
        simulation.run(3600.0);

        stats.exportCSV("simulation_results.csv");
        System.out.println("Simulation completed!");


    }
}