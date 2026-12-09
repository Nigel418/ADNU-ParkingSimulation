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
        if (currentTime >= simulation.getWindowEnd()) {
            return; //stop generation of cars
        }

        //Poisson process -- scheduling next arrival with its rate coming from SimulationConfig
        simulation.scheduleNextArrival(currentTime);
        
        //creating vehicle and its chosen gate
        Vehicle vehicle = generateRandomVehicle(simulation, currentTime);
        simulation.getStats().recordArrival(vehicle);

        Gate chosenGate = simulation.getEntryGateStrategy().chooseGate(vehicle);
        Lane entryLane = chosenGate.getLane(Direction.ENTRY);
        
        // Route to entry lane (start inspection at once if idle, otherwise queue)
        simulation.sendToLane(entryLane, vehicle);
    }


    //Motorcycles to vehicle ratio is 2:1
    private Vehicle generateRandomVehicle(Simulation simulation, double currentTime) {
        SimulationConfig config = simulation.getConfig();
        Random attributes = simulation.getAttributeRNG();

        boolean isMotorcycle = attributes.nextDouble() < config.getDouble("motorcycleShare");
        Driver driver = generateRandomDriver(attributes, config);

        // every random quantity is drawn for EVERY vehicle (cars and motorcycles) so the
        // streams stay aligned between scenarios
        double dwellTime = simulation.sampleDwellTime();
        double patience = simulation.samplePatience();
        double inspectionFactor = simulation.sampleInspectionFactor();

        int id = simulation.getNextVehicleId();
        Vehicle vehicle;
        if (isMotorcycle) {
            vehicle = new Motorcycle(id, currentTime, driver, dwellTime);
            vehicle.setMeanInspectionTime(config.getDouble("motorcycleInspectionTime"));
        } else {
            vehicle = new Car(id, currentTime, driver, dwellTime);
            vehicle.setMeanInspectionTime(config.getDouble("carInspectionTime"));
        }
        vehicle.setPatience(patience);
        vehicle.setInspectionFactor(inspectionFactor);
        return vehicle;
    }

    //generate drivertype (stu - 60%, f - 30%, g - 10%)
    private Driver generateRandomDriver(Random attributes, SimulationConfig config) {
        double roll = attributes.nextDouble();
        double student = config.getDouble("studentShare");
        double faculty = config.getDouble("facultyShare");

        if(roll < student) {
            return new StudentDriver();
        } else if (roll < student + faculty) {
            return new FacultyDriver();
        } else {
            return new GuestDriver();
        }
    }
}

