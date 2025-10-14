Blog Post 1 - Week 4: Initial Design and Task A
Date: Week 4, Thursday

Initial Thoughts on Architecture
When I first approached this assignment, my main concern was how to organize the class hierarchy. The spec mentions trains, stations, loads, and tracks, so I knew I'd need abstract base classes for extensibility.

Key Design Decision 1:

I decided to use abstract classes for Station, Train, Load, and Track because:

They all share common attributes (IDs, positions/weights)
They need concrete helper methods (getters/setters)
The "is-a" relationship is clear (PassengerTrain IS-A Train)
However, for Comparable<Train>, I used an interface because:
It defines (sorting) without implementation


Key Design Decision 2: Route Validation Logic

For Task A, I needed to validate routes for cyclical vs linear patterns. Initially, I considered putting this logic inside the Train class, but that would violate the Single Responsibility Principle - Train should manage its own state, not validate routes.

Instead, I placed route validation helper methods in TrainsController:
    private boolean isTrackBetween(String station1, String station2)
    private boolean isCyclicalRoute(List<String> route)
    private boolean hasAllConsecutiveTracks(List<String> route)
    public String getRouteType(List<String> route)

This shows high cohesion - the controller handles logic like validation, while individual trains handle their own movement.

Initial Class Structure
text
Station (abstract)
 - PassengerStation (max 2 trains)
 - CargoStation (max 4 trains)
 - CentralStation (max 8 trains)
 - DepotStation (max 8 trains)

Train (abstract)
 - PassengerTrain (linear only)
 - CargoTrain (linear only)
 - BulletTrain (cyclical allowed)

Load (abstract)
 - Passenger (fixed 70kg)
 - Cargo (variable weight)
 - PerishableCargo (extends Cargo, with expiry)

Track (abstract)
 - NormalTrack (durability 10, unbreakable)

This follows the Open/Closed Principle - open for extension (new train/station types), closed for modification (base classes remain stable).

Blog Post 2 - Week 4:
Date: Week 4, Saturday

Evolution of Design:
As I implemented Task B, I realized my initial design had too much logic in TrainsController.simulate(). It was handling:

Embarking loads
Moving trains
Disembarking loads
Deteriorating perishables

This violates Single Responsibility Principle and creates tight coupling. Each simulation had 200+ lines of code!

Key Design Decision 3:

I delegated route navigation to the Train class:

    public String getNextStationId()
    public void moveToNextStation()
    public List<String> getExtendedRoute()
    public boolean isStationInRoute(String stationId)

This follows Law of Demeter - Train knows its own route, so it should handle route logic. The controller shouldn't need to know route implementation details.

Key Design Decision 4:

I added hasCapacity(Load load) to Train instead of checking capacity in the controller:

    public boolean hasCapacity(Load load) {
        return (getCurrentLoadWeight() + load.getWeight()) <= maxCapacity;
    }

This encapsulates capacity logic within Train and reduces coupling between controller and train internals.

Key Design Decision 5:

The tricky part was checking if a train can reach a destination before cargo expires. I created a helper method:

    private boolean canReachDestinationInTime(Train train, String destinationStationId, int ticksAvailable)

This uses getExtendedRoute() to calculate distance and travel time. I considered putting this inside Train, but it requires knowledge of the entire station network (positions, distances), which the controller manages. This is a necessary dependency - the controller orchestrates system-wide calculations.

Challenge Faced: Cargo Slowdown Calculation

The spec says "1% slowdown per kg," which means:

text
slowdown = weight * 0.01
speed = baseSpeed * (1 - slowdown/100)

I initially forgot to divide by 100, which caused trains to become stuck with any cargo. This taught me to test edge cases thoroughly.

Key Design Decision 6:

Looking at my UML, I had to decide:

Station - Train (composition): Trains at a station depend on that station's existence in the simulation context
Train - Load (composition): Loads on a train are tightly bound to that train
Station - Load (aggregation): Loads waiting at a station exist independently
TrainsController - Station/Train/Track/Load (aggregation): All entities exist independently

This distinction was important for understanding object lifecycles.

Refactoring for Cohesion
After Task B, I reviewed my code for cohesion issues:

Train class: High cohesion (all methods relate to train state/movement)
Station class: High cohesion (all methods relate to station capacity/loads)
TrainsController: Lower cohesion but unavoidable, follows spec minimally

I couldn't fully refactor the controller without breaking the API, but I noted this as a design smell for future improvements.

Blog Post 3 - Week 5:
Date: Week 5, Monday

Design Decisions for Extensibility
Even though I only implemented Tasks A and B, I designed with Task C in mind:

Key Design Decision 7: Abstract Track Class

I made Track abstract even though only NormalTrack exists:


    public abstract class Track {
        private int durability;
        // ...
    }

This allows for future BreakableTrack implementation without modifying existing code (Open/Closed Principle).

Key Design Decision 8:

I implemented isExpired() and decrementTick() in the Load base class with default implementations:

    public boolean isExpired() { return false; }
    public void decrementTick() { return; }

This follows Liskov Substitution Principle - any Load subclass can override these methods without breaking expectations. PerishableCargo overrides both, while Passenger and Cargo use the defaults.

Testing Strategy
I wrote extensive black-box tests using the InfoResponse classes:

Route validation edge cases
Movement with full stations
Load embarking/disembarking
Perishable cargo expiration timing
Cargo slowdown calculations

This taught me to test boundary conditions (e.g., cargo with exactly 0 ticks left, trains at exact distance threshold).

I'm satisfied with my implementation of Tasks A and B, and confident the architecture can handle Task C without major refactoring. The modular design paid off when adding new features (perishable cargo, slowdown mechanics) - I only modified subclasses, not base classes.

Blog Post 3 - Week 5:
Date: Week 5, Tuesday

What I Did
Implemented track durability mechanics where trains damage tracks based on cargo weight using the formula 1 + ceil(weight/1000). Tracks break at 0 durability and auto-repair at +1 per tick.

Key Challenges
Simulation Stage Ordering: The biggest issue was getting the correct order of operations. Final order: Embark → Move → Damage → Disembark → Repair → Update Track Type → Deteriorate. Damage must happen BEFORE disembark, otherwise trains have zero cargo weight!

Phantom Damage Bug: Trains stuck on broken tracks kept damaging them because previousStationId wasn't being reset. Fixed by setting previousStationId = currentStationId when movement is blocked.

Train Location Tracking: Had to add currentTrackId field to track when trains are between stations vs. at stations, as getTrainInfo() needs to return track ID during transit.

Test Data Issues: Many tests failed because heavy cargo (5000kg+) caused too much slowdown. Had to use 1-2km distances and multiple lighter trains instead of single heavy trains.

Testing
Created 5 essential tests covering damage calculation, track breaking, auto-repair, state transitions (BROKEN ↔ UNBROKEN), and movement blocking.

Time Spent
~4 hours debugging stage ordering and fixing the phantom damage issue.

Getting assignment ready for submission not attempting any further tasks.

Overall Reflection
What Went Well:

Abstract class hierarchies allowed easy extension
Delegation reduced coupling and improved cohesion
Helper methods in controller kept logic organized
Comprehensive testing caught edge cases early

Challenges Faced:

Tick timing: Understanding the order of loading, unloading and moving the train required careful reading of the spec diagram
Route navigation: Implementing linear route reversal (forward/backward movement) was complex
Cargo slowdown formula: Off-by-factor-of-100 error taught me to validate calculations

Areas for Improvement:

TrainsController.simulate() is still too long - could extract methods like embarkLoads(), moveTrains(), disembarkLoads()

Defensive programming: Added null checks for edge cases (single-station routes), but spec assumes valid inputs. This was mainly because of paranoia from me testing through the frontend.

