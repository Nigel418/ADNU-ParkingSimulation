package engine;
import model.Vehicle;
import model.Gate;
import model.GuestDriver;
import model.Direction;
import model.FacultyDriver;
import model.Lane;
import model.Motorcycle;
import model.Car;
import model.StudentDriver;
import engine.strategy.EntryGateStrategy;
import model.Driver;

import java.util.Random;

public class ArrivalEvent extends Event{
    
    public ArrivalEvent(double time){
        super(time);
    }

    @Override
    public void process(Simulation simulation) {

        double currentTime = simulation.now();

        //check if it is still peak window 8:00 - 9:00 am
        //We will measure in seconds because inspection times use seconds as their unit
        double peakWindowEnd = 3600.0;
        if (currentTime >= peakWindowEnd) {
            return; //stop generation of cars
        }

        //Utilizing Poisson Process Formula for arrivals
        double arrivalRate = 2.0;
        Random rng = simulation.getRNG();
        double interArrivalTime = -Math.log(1.0 - rng.nextDouble()) / arrivalRate;
        //adds to the time in the simulation assuming not over 3600
        double nextArrivalTime = currentTime + interArrivalTime;  

        if(nextArrivalTime <= peakWindowEnd) {
            simulation.schedule(new ArrivalEvent(nextArrivalTime));
        }

        //creating vehicle and its chosen gate
        Vehicle vehicle = generateRandomVehicle(rng, currentTime, simulation);

        EntryGateStrategy gateStrategy = simulation.getEntryGateStrategy();
        Gate chosenGate = gateStrategy.chooseGate(vehicle);

        Lane entryLane = chosenGate.getLane(Direction.ENTRY);

        // Route to entry lane
        if(!entryLane.isBusy()) {
            entryLane.setBusy(true);
            double serviceDuration = vehicle.inspectionTime();
            double serviceEndTime = currentTime + serviceDuration;
            simulation.schedule(new ServiceEndEvent(serviceEndTime, vehicle, entryLane));
        } else {
            entryLane.enqueue(vehicle);
        }

    }   

    //Motorcycles to vehicle ratio is 2:1
    private Vehicle generateRandomVehicle(Random rng, double currentTime, Simulation simulation) {
        boolean isMotorcycle = rng.nextDouble() < (2.0 / 3.0);

        int id = simulation.getNextVehicleId();

        double dwellTime = 3600.0 + (rng.nextDouble() * 10800.0); //dwell time for a car in campus is long since its rush hour

        Driver driver = generateRandomDriver(rng);
        if (isMotorcycle) {
            return new Motorcycle(id, currentTime, driver, dwellTime);
        } else {
            return new Car(id, currentTime, driver, dwellTime);
        }
    }

    //generate drivertype
    private Driver generateRandomDriver(Random rng) {
        double roll = rng.nextDouble();

        if(roll < 0.6) {
            return new StudentDriver();
        } else if (roll < 0.9) {
            return new FacultyDriver();
        } else {
            return new GuestDriver();
        }
    }
}

