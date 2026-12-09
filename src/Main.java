import engine.Simulation;
import engine.SimulationConfig;
import engine.StatisticsCollector;
import engine.strategy.WeightedSplitStrategy;
import engine.strategy.ZoneAffinityStrategy;
import engine.strategy.StandardZoneSelectionStrategy;
import engine.strategy.EntryGateStrategy;
import engine.strategy.ShortestQueueStrategy;

import model.Gate;
import model.ParkingZone;
import model.TwoWayGate;
import model.ExitOnlyGate;
import model.GeneralZone;
import model.MotorcycleZone;
import model.FacultyZone;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;



public class Main {

    static final int REPLICATIONS = 30;   // independent seeds per scenario
    static final long BASE_SEED = 42L;

    // 95% student t critical values

    static final double[] T95 = {12.706, 4.303, 3.182, 2.776, 2.571, 2.447, 2.365, 2.306, 2.262, 2.228, 2.201, 2.179, 
                                2.160, 2.145, 2.131, 2.120, 2.110, 2.101, 2.093, 2.086, 2.080, 2.074, 2.069, 2.064, 2.060, 2.056, 
                                2.052, 2.048, 2.045, 2.042};


    static class Scenario {
        String name;
        double arrivalRatePerHour;
        boolean shortestQueue;
        Scenario(String name, double arrivalRatePerHour, boolean shortestQueue) {
            this.name = name;
            this.arrivalRatePerHour = arrivalRatePerHour;
            this.shortestQueue = shortestQueue;
        }
    }

    //LAYOUT OF CAMPUS

    // Adding gates
    static List<Gate> buildGates() {
        List<Gate> gates = new ArrayList<>();
        gates.add(new TwoWayGate(1));
        gates.add(new TwoWayGate(2));
        gates.add(new ExitOnlyGate(3));
        return gates;
    }

    // Adding Zones
    // faculty 32+10+21+9 = 72, guest/student 50+29 = 79. 3rd number is initial occupancy at 8:00am
    static List<ParkingZone> buildZones() {
        List<ParkingZone> zones = new ArrayList<>();
        zones.add(new FacultyZone(ParkingZone.ALINGAL_BACK, 32, 20));
        zones.add(new FacultyZone(ParkingZone.ALINGAL_FRONT_FACULTY, 10, 6));
        zones.add(new FacultyZone(ParkingZone.BELARDO, 21, 13));
        zones.add(new FacultyZone(ParkingZone.TENNIS_COURT, 9, 5));
        zones.add(new GeneralZone(ParkingZone.ALINGAL_FRONT, 50, 35));
        zones.add(new GeneralZone(ParkingZone.COCO_CAFE, 29, 20));
        zones.add(new MotorcycleZone(ParkingZone.DOLAN, 500, 120));
        return zones;
    }

    //EXIT GATE PREFERENCE (gate 1,2 and 3)
    static Map<String, double[]> buildAffinity() {
        Map<String, double[]> m = new HashMap<>();
        m.put(ParkingZone.BELARDO, new double[]{0.15, 0.70, 0.15});
        m.put(ParkingZone.DOLAN, new double[]{0.15, 0.70, 0.15});
        m.put(ParkingZone.ALINGAL_FRONT, new double[]{0.35, 0.05, 0.60});
        m.put(ParkingZone.ALINGAL_FRONT_FACULTY, new double[]{0.35, 0.05, 0.60});
        m.put(ParkingZone.ALINGAL_BACK, new double[]{0.45, 0.05, 0.50});
        m.put(ParkingZone.TENNIS_COURT, new double[]{0.45, 0.10, 0.45}); // paper's two sections disagree (45/10/45 vs 45/5/50)
        m.put(ParkingZone.COCO_CAFE, new double[]{0.60, 0.05, 0.35});
        return m;
    }

    // Counted as one simulation run

    static StatisticsCollector runOnce(SimulationConfig config, boolean shortestQueue) {
        List<Gate> gates = buildGates();
        List<ParkingZone> zones = buildZones();
        StatisticsCollector stats = new StatisticsCollector();

        Simulation simulation = new Simulation(gates, zones, config, stats);

        // strategies get their own random streams from the simulation
        EntryGateStrategy entry = shortestQueue ? new ShortestQueueStrategy(gates) : new WeightedSplitStrategy(gates, config.getDouble("gate1Share"), simulation.getEntryGateRNG());
        simulation.setEntryGateStrategy(entry);
        simulation.setExitGateStrategy(new ZoneAffinityStrategy(buildAffinity(), gates, simulation.getExitGateRNG()));
        simulation.setZoneSelectionStrategy(new StandardZoneSelectionStrategy());

        simulation.run(config.getDouble("peakWindowDuration"));
        return stats;
    }

    // replication stats

    static double[] meanAndHalfWidth(List<Double> xs) {
        int n = xs.size();
        double mean = 0;
        for (double x : xs) mean += x;
        mean /= n;
        double var = 0;
        for (double x : xs) var += (x - mean) * (x - mean);
        var = n > 1 ? var / (n - 1) : 0;
        double t = (n - 1) >= 1 && (n - 1) <= 30 ? T95[n - 2] : 1.96;
        return new double[]{mean, Math.sqrt(var), t * Math.sqrt(var / n)};
    }

    public static void main(String[] args) {
        System.out.println("ADNU Campus Parking Lot and Mobility Simulator");

        SimulationConfig base = new SimulationConfig();
        base.setSeed(BASE_SEED);

        // 1) One reproducible baseline run (same file name as before)
        StatisticsCollector single = runOnce(base, false);
        single.exportCSV("simulation_results.csv");

        // Scenarios and replications
        List<Scenario> scenarios = new ArrayList<>();
        scenarios.add(new Scenario("Baseline: weighted 75/25 entry", 180, false));
        scenarios.add(new Scenario("Benchmark: shortest-queue entry", 180, true));
        scenarios.add(new Scenario("Surge (+50%): weighted 75/25 entry", 270, false));
        scenarios.add(new Scenario("Surge (+50%): shortest-queue entry", 270, true));

        String[] headline = {"Total Arrivals", "Overflow Outside", "Overflow Rate (% of car arrivals)",
                "Avg Entry Wait (s)", "Max Entry Wait (s)", "Vehicles Still In Entry Gates At Window End",
                "Gate1 ENTRY Avg Wait (s)", "Gate1 ENTRY Utilization", "Gate1 ENTRY Avg Queue Length", "Gate1 ENTRY Queue At Window End",
                "Gate2 ENTRY Avg Wait (s)", "Gate2 ENTRY Utilization", "Gate2 ENTRY Avg Queue Length", "Gate2 ENTRY Queue At Window End",
                "Avg Parking Wait (s)"};

        try (PrintWriter csv = new PrintWriter(new FileWriter("replication_results.csv"))) {
            csv.println("Scenario,Metric,Mean,StdDev,CI95_HalfWidth,Replications");

        //Simulation Engine
        for (Scenario sc : scenarios) {
                List<Map<String, Double>> runs = new ArrayList<>();
                for (int i = 0; i < REPLICATIONS; i++) {
                    SimulationConfig cfg = base.copy();
                    cfg.setScenario(sc.name);
                    cfg.setSeed(BASE_SEED + i);                       // same seeds in every scenario
                    cfg.setParameter("arrivalRatePerHour", sc.arrivalRatePerHour);
                    runs.add(runOnce(cfg, sc.shortestQueue).summary());
                }

                Map<String, double[]> agg = new LinkedHashMap<>();
                for (String metric : runs.get(0).keySet()) {
                    List<Double> values = new ArrayList<>();
                    for (Map<String, Double> r : runs) values.add(r.get(metric));
                    double[] a = meanAndHalfWidth(values);
                    agg.put(metric, a);
                    csv.println("\"" + sc.name + "\"," + metric + "," + StatisticsCollector.format(a[0]) + ","
                            + StatisticsCollector.format(a[1]) + "," + StatisticsCollector.format(a[2]) + "," + REPLICATIONS);
                }

                System.out.println();
                System.out.println("=== " + sc.name + "  (" + sc.arrivalRatePerHour + " veh/h, " + REPLICATIONS + " seeds, mean +/- 95% CI) ===");
                for (String metric : headline) {
                    double[] a = agg.get(metric);
                    System.out.printf("  %-38s %10.2f +/- %.2f%n", metric, a[0], a[2]);
                }

            }
        } catch (IOException e) {
            e.printStackTrace(); 
        }

        System.out.println();
        System.out.println("Simulation completed! Wrote simulation_results.csv and replication_results.csv");
    }
}