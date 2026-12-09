# ADNU-Parking-and-Mobility-Simulator

A Java-based parking and mobility simulation system based off the campus environment of Ateneo de Naga University, developed in partial fulfillment for the requirements of CSMC211 (Object-oriented Programming).

## Project Status

### Project Development
November 24 to December 4 - Established the initial project structure and the necessary blueprints by creating two main packages: `model` and `engine`.


December 5 - Began developing with `model` component first as it was significantly easier to start work on, and its components was the foundation needed for the rest of the project.


December 6 - Focused on implementing the core entities based on the UML diagram, including `Driver`, `Vehicle`, `ParkingZone` and `Lane`. 


December 7 - Completed all the classes in the `model` component, including their child classes, then development went to the `engine` package.


December 8  - Completed all the classes in the `engine` component, including their child classes, then development went to the `main` file for testing.


December 9 to now - 

1. added illegal state exception for zones with undefined or mispelt zones in `src/engine/strategy/ZoneAffinityStrategy.java` 

2. altered source code to fit new simulation in `src/engine/strategy/WeightedSplitStrategy.java` 

3. altered structure to fit new functions in `src/engine/strategy/ShortestQueueStrategy.java`

4. Altered arrival event with new simulation functions as well as altering of `drivertype in src/engine/ArrivalEvent.java`

5. added functions to event that are used in simulation, as well as altering departure event and adding a simulation function that is vehicle to exit in `src/engine/DepartureEvent.java`

6. added private long sequence to event in `src/engine/Event.java`

7. made minor adjustments to source code of patienceexpiry class in `src/engine/PatienceExpiryEvent.java`

8. Altered ServiceEndEvent to new simulation  process `src/engine/ServiceEndEvent.java`

9. added comments `src/engine/strategy/StandardZoneSelectionStrategy.java`








## Features of the Simulation

-

## Project Structure



## Requirements

-

## How To Run

- 