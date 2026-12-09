# ADNU-Parking-and-Mobility-Simulator

A backend-only, discrete-event simulation of the morning rush (8:00–9:00 am) at a university campus, written in Java using the four pillars of object-oriented programming. It models how students, faculty and guests arrive by car or motorcycle, queue for gate inspection, look for parking under zone restrictions, wait with limited patience, and leave through the gates.

**Group members:** Javy T. Balane, Jullian Jay T. Ordinario, Nigel Benedict C. Pepino, Gian Audric Saavedra

---

## What This Project Answers

- How long do vehicles wait at each entry gate, and how busy is each gate?
- How many cars give up and park outside because the lots are full (overflow)?
- Does a smarter gate-selection rule (shortest queue) beat the fixed 75/25 split?
- What happens when arrivals surge by 50%?

## Features of The Simulation

- **Event-driven engine**: the clock jumps from event to event (arrival, inspection complete, parking, patience expiry, departure).
- **Poisson arrivals** with a configurable rate (vehicles per hour).
- **Single-server FIFO lane** at every gate, with time-weighted queue length and utilization.
- **Parking rules by driver type**: faculty-only, general (guest/student, also open to faculty) and motorcycle zones.
- **Limited patience**: cars wait 8–10 minutes for a slot, then give up (overflow).
- **Reproducible randomness**: one master seed splits into independent random streams, so changing a gate strategy never changes the arrivals.
- **Replications with confidence intervals**: each scenario runs 30 seeds and reports the mean and 95% CI.
- **Pre-parked vehicles** at 8:00 (non-empty start).

## Project Structure

```
src/
├── Main.java                         # builds the campus, runs scenarios, writes CSVs
├── engine/
│   ├── Simulation.java               # clock, event queue, lanes, parking, random streams
│   ├── SimulationConfig.java         # all tunable parameters (seed, rates, times, ...)
│   ├── StatisticsCollector.java      # waits, queues, occupancy, overflow, CSV export
│   ├── Event.java                    # abstract event
│   ├── ArrivalEvent.java
│   ├── ServiceEndEvent.java          # inspection / exit finished
│   ├── PatienceExpiryEvent.java
│   ├── DepartureEvent.java
│   └── strategy/
│       ├── EntryGateStrategy.java        (WeightedSplitStrategy, ShortestQueueStrategy)
│       ├── ExitGateStrategy.java         (ZoneAffinityStrategy, UniformStrategy)
│       └── ZoneSelectionStrategy.java    (StandardZoneSelectionStrategy)
└── model/
    ├── Vehicle (Car, Motorcycle)
    ├── Driver (StudentDriver, GuestDriver, FacultyDriver)
    ├── ParkingZone (FacultyZone, GeneralZone, MotorcycleZone)
    ├── Gate (TwoWayGate, ExitOnlyGate)
    └── Lane, Direction, DriverType, VehicleType
```

## Project Development


**November 24 to December 4** - Established the initial project structure and the necessary blueprints by creating two main packages: `model` and `engine`.


**December 5** - Began developing with `model` component first as it was significantly easier to start work on, and its components was the foundation needed for the rest of the project.


**December 6** - Focused on implementing the core entities based on the UML diagram, including `Driver`, `Vehicle`, `ParkingZone` and `Lane`. 


**December 7** - Completed all the classes in the `model` component, including their child classes, then development went to the `engine` package.


**December 8**  - Completed all the classes in the `engine` component, including their child classes, then development went to the `main` file for testing.


**December 9**:

1. added illegal state exception for zones with undefined or mispelt zones in `src/engine/strategy/ZoneAffinityStrategy.java` 

2. altered source code to fit new simulation in `src/engine/strategy/WeightedSplitStrategy.java` 

3. altered structure to fit new functions in `src/engine/strategy/ShortestQueueStrategy.java`

4. Altered arrival event with new simulation functions as well as altering of `drivertype in src/engine/ArrivalEvent.java`

5. added functions to event that are used in simulation, as well as altering departure event and adding a simulation function that is vehicle to exit in `src/engine/DepartureEvent.java`

6. added private long sequence to event in `src/engine/Event.java`

7. made minor adjustments to source code of patienceexpiry class in `src/engine/PatienceExpiryEvent.java`

8. Altered ServiceEndEvent to new simulation  process `src/engine/ServiceEndEvent.java`

9. added comments `src/engine/strategy/StandardZoneSelectionStrategy.java`

10. Made the necessary changes to produce accurate results within the **new simulation**

## Object-oriented design

| Pillar | Where it is used |
|---|---|
| **Abstraction** | `Vehicle`, `Driver`, `ParkingZone`, `Gate` and `Event` are abstract and define what subclasses must provide. |
| **Inheritance** | `Car`/`Motorcycle`, the three driver types, the three zone types and the two gate types extend their parents. |
| **Polymorphism** | `canPark()`, `inspectionTime()`, `zoneOrder()`, `canEnter()`, `process()` and the strategy interfaces behave differently per subclass, chosen at runtime. |
| **Encapsulation** | State such as a lane's queue and busy flag, or a zone's occupancy, is private and changed only through methods. |

The code is organised into two packages: **model** (the entities) and **engine** (event processing and simulation control).

## Requirements

- JDK 17 or newer
- No external libraries

## How to Build and Run

Run these from the folder that contains `src/`.

**Linux / macOS / Git Bash**

```bash
javac -d out $(find src -name "*.java")
java -cp out Main
```

**Windows PowerShell**

```powershell
javac -d out (Get-ChildItem -Recurse src -Filter *.java).FullName
java -cp out Main
```

## Expected Output
| File | Contents |
|---|---|
| `simulation_results.csv` | Every Metric for one reproducable run. With the addition of a count of events processed by type |
| `replication_results.csv` | Mean, standard deviation and 95% CI half-width (Margin of Error) of every metric for each scenario, over 30 seeds. (Essentially it tells us how accurate our mean is across 30 randomized seeds) |

## Campus Layout

### Gates

| Gates | Entry | Exit | Notes |
|---|---|---|---|
| 1 | yes | yes | Main gate receives 75% of its arrivals |
| 2 | yes | yes | Second Gate recieves 25% of its arrivals |
| 3 | no | yes | Exit only gate situated next to parking areas |

*Entry lanes inspect vehicles, 30 seconds for cars and 20 seconds for motorcycles*

### Parking Zones

| Zone | Type | Capacity |
|---|---|---|
| Alingal Building (Back) | Faculty | 32 |
| Alingal Building (Front) | Faculty | 10 |
| Alingal Building (Front) | Guest/Student | 50 |
| Belardo Building | Faculty | 21 |
| Tennis Court | Faculty | 9 |
| Coco Cafe | Guest/Student | 29 |
| Dolan Building | Motorcycle | unlimited |

*Faculty total of 72. Guest/Student total of 79. Capacities use lower end of the ranges observed on campus*

## Configuration

Parameters live in `SimulationConfig.java` (`loadDefaultParameters`). Times are in seconds.

| Parameter | Default | Meaning |
|---|---|---|
| `arrivalRatePerHour` | 180 | Poisson arrival rate |
| `peakWindowDuration` | 3600 | Length of the rush window |
| `motorcycleShare` | 0.6667 | 2 motorcycles per car |
| `studentShare` / `facultyShare` | 0.60 / 0.30 | Guests are the remaining 10% |
| `gate1Share` | 0.75 | Weighted entry split |
| `carInspectionTime` / `motorcycleInspectionTime` | 30 / 20 | Mean inspection time |
| `inspectionSpread` | 0.25 | Inspection = mean × Uniform(0.75, 1.25) |
| `exitServiceTime` | 5 | Time to pass an exit lane |
| `patienceMin` / `patienceMax` | 480 / 600 | 8–10 minutes of patience |
| `dwellMean` / `dwellSd` / `dwellMin` | 9000 / 3600 / 900 | Normal dwell time, truncated |

### Key Data Points

- **Entry wait** (average and max) per gate, plus lane **utilization** and **queue length** (time-averaged).
- **Overflow Outside**: cars that gave up waiting for a slot, and the overflow rate as a share of car arrivals.
- **Vehicles Still In Entry Gates At Window End**: backlog at 9:00. *Read this together with overflow*: a car stuck at the gate has not yet competed for a slot, so a congested gate can make overflow look artificially low.
- **Zone occupancy**: at window end, time-averaged and peak.

## Scope

**In scope:** morning rush with a non-empty start, three gates, zone restrictions by driver type, patience and overflow, gate-selection strategies, parking availability and gate congestion analysis.

**Out of scope:** GUI, live data, road layout and pathfinding, pedestrians, weather, accidents and violations, PWD or assigned spaces.