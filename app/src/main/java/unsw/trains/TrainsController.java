package unsw.trains;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import unsw.exceptions.InvalidRouteException;
import unsw.response.models.*;
import unsw.trains.loads.Cargo;
import unsw.trains.loads.Load;
import unsw.trains.loads.Passenger;
import unsw.trains.loads.PerishableCargo;
import unsw.trains.stations.CargoStation;
import unsw.trains.stations.CentralStation;
import unsw.trains.stations.DepotStation;
import unsw.trains.stations.PassengerStation;
import unsw.trains.stations.Station;
import unsw.trains.tracks.BreakableTrack;
import unsw.trains.tracks.NormalTrack;
import unsw.trains.tracks.Track;
import unsw.trains.trains.Train;
import unsw.trains.trains.PassengerTrain;
import unsw.trains.trains.CargoTrain;
import unsw.trains.trains.BulletTrain;
import unsw.utils.Position;
import unsw.utils.TrackType;

/**
 * The controller for the Trains system.
 *
 * The method signatures here are provided for you. Do NOT change the method signatures.
 */
public class TrainsController {
    private ArrayList<Station> stations;
    private ArrayList<Track> tracks;
    private ArrayList<Train> trains;
    private ArrayList<Load> loads;

    public TrainsController() {
        this.stations = new ArrayList<>();
        this.tracks = new ArrayList<>();
        this.trains = new ArrayList<>();
        this.loads = new ArrayList<>();
    }

    // helper functions
    private boolean isTrackBetween(String station1, String station2) {
        for (Track t : tracks) {
            String from = t.getFromStationId();
            String to = t.getToStationId();
            if ((from.equals(station1) && to.equals(station2)) || (from.equals(station2) && to.equals(station1))) {
                return true;
            }
        }
        return false;
    }

    private boolean isCyclicalRoute(List<String> route) {
        if (route.size() < 3) {
            return false;
        }
        return isTrackBetween(route.get(0), route.get(route.size() - 1));
    }

    private boolean hasAllConsecutiveTracks(List<String> route) {
        for (int i = 0; i < route.size() - 1; i++) {
            if (!isTrackBetween(route.get(i), route.get(i + 1))) {
                return false;
            }
        }
        return true;
    }

    public String getRouteType(List<String> route) {
        if (!hasAllConsecutiveTracks(route)) {
            return "invalid";
        } else if (isCyclicalRoute(route)) {
            return "cyclical";
        } else {
            return "linear";
        }
    }

    private Station findStationById(String stationId) {
        for (Station station : stations) {
            if (station.getStationId().equals(stationId)) {
                return station;
            }
        }
        return null;
    }

    private Track findTrackById(String trackId) {
        for (Track track : tracks) {
            if (track.getTrackId().equals(trackId)) {
                return track;
            }
        }
        return null;
    }

    private Train findTrainById(String trainId) {
        for (Train train : trains) {
            if (train.getTrainId().equals(trainId)) {
                return train;
            }
        }
        return null;
    }

    private boolean canReachDestinationInTime(Train train, String destinationStationId, int ticksAvailable) {
        List<String> extendedRoute = train.getExtendedRoute();
        int destIndex = -1;
        for (int i = 1; i < extendedRoute.size(); i++) {
            if (extendedRoute.get(i).equals(destinationStationId)) {
                destIndex = i;
                break;
            }
        }

        if (destIndex == -1) {
            return false;
        }

        Position currentPos = train.getPosition();
        double speed = train.getSpeed();
        int totalTicks = 0;

        for (int i = 1; i <= destIndex; i++) {
            String nextStationId = extendedRoute.get(i);
            Station nextStation = findStationById(nextStationId);
            Position nextStationPos = nextStation.getPosition();

            double distance = currentPos.distance(nextStationPos);

            int ticksToStation = (int) Math.ceil(distance / speed);

            totalTicks += ticksToStation;
            currentPos = nextStationPos;
        }

        return totalTicks <= ticksAvailable;
    }

    private Track findTrackBetween(String station1, String station2) {
        for (Track track : tracks) {
            String from = track.getFromStationId();
            String to = track.getToStationId();
            if ((from.equals(station1) && to.equals(station2)) || (from.equals(station2) && to.equals(station1))) {
                return track;
            }
        }
        return null;
    }

    public void createStation(String stationId, String type, double x, double y) {
        Station station = null;

        switch (type) {
        case "PassengerStation":
            station = new PassengerStation(stationId, x, y);
            break;
        case "CargoStation":
            station = new CargoStation(stationId, x, y);
            break;
        case "CentralStation":
            station = new CentralStation(stationId, x, y);
            break;
        case "DepotStation":
            station = new DepotStation(stationId, x, y);
            break;
        default:
            return;
        }

        stations.add(station);
    }

    public void createTrack(String trackId, String fromStationId, String toStationId) {
        Track track = new NormalTrack(trackId, fromStationId, toStationId);
        tracks.add(track);

    }

    public void createTrain(String trainId, String type, String stationId, List<String> route)
            throws InvalidRouteException {
        Station station = findStationById(stationId);
        if (station == null || station.isFull()) {
            return;
        }

        String routeType = getRouteType(route);
        if ((type.equals("PassengerTrain") || type.equals("CargoTrain")) && routeType.equals("cyclical")) {
            throw new InvalidRouteException("Invalid train type on cyclical route");
        }

        Train train = null;
        switch (type) {
        case "PassengerTrain":
            train = new PassengerTrain(trainId, stationId, route, routeType);
            break;
        case "CargoTrain":
            train = new CargoTrain(trainId, stationId, route, routeType);
            break;
        case "BulletTrain":
            train = new BulletTrain(trainId, stationId, route, routeType);
            break;
        default:
            return;
        }

        if (station != null) {
            train.setPosition(station.getPosition());
        }
        station.addTrain(train);
        trains.add(train);
    }

    public List<String> listStationIds() {
        List<String> ids = new ArrayList<>();
        for (Station station : stations) {
            ids.add(station.getStationId());
        }
        return ids;
    }

    public List<String> listTrackIds() {
        List<String> ids = new ArrayList<>();
        for (Track track : tracks) {
            ids.add(track.getTrackId());
        }
        return ids;
    }

    public List<String> listTrainIds() {
        List<String> ids = new ArrayList<>();
        for (Train train : trains) {
            ids.add(train.getTrainId());
        }
        return ids;
    }

    public TrainInfoResponse getTrainInfo(String trainId) {
        Train train = findTrainById(trainId);
        String location;
        if (train.getCurrentTrackId() != null) {
            location = train.getCurrentTrackId();
        } else {
            location = train.getStationId();
        }
        String type = train.getType();
        Position position = train.getPosition();

        List<LoadInfoResponse> loadInfos = new ArrayList<>();
        for (Load load : train.getLoads()) {
            loadInfos.add(new LoadInfoResponse(load.getLoadId(), load.getType()));
        }

        return new TrainInfoResponse(trainId, location, type, position, loadInfos);
    }

    public StationInfoResponse getStationInfo(String stationId) {
        Station station = findStationById(stationId);
        String type = station.getClass().getSimpleName();
        Position position = station.getPosition();

        List<LoadInfoResponse> loadInfos = new ArrayList<>();
        for (Load load : station.getLoads()) {
            loadInfos.add(new LoadInfoResponse(load.getLoadId(), load.getType()));
        }

        List<TrainInfoResponse> trainInfos = new ArrayList<>();
        for (Train train : station.getTrains()) {
            TrainInfoResponse trainInfo = new TrainInfoResponse(train.getTrainId(), train.getStationId(),
                    train.getType(), train.getPosition());
            trainInfos.add(trainInfo);
        }
        return new StationInfoResponse(stationId, type, position, loadInfos, trainInfos);
    }

    public TrackInfoResponse getTrackInfo(String trackId) {
        Track track = findTrackById(trackId);
        String fromStationId = track.getFromStationId();
        String toStationId = track.getToStationId();
        TrackType type = track.getTrackType();
        int durability = track.getDurability();

        return new TrackInfoResponse(trackId, fromStationId, toStationId, type, durability);
    }

    public void simulate() {

        // Embark load 
        Collections.sort(trains);
        for (Station station : stations) {
            List<Train> trainsAtStation = new ArrayList<>(station.getTrains());
            Collections.sort(trainsAtStation);

            for (Train train : trainsAtStation) {
                if (train.getRoute() == null || train.getRoute().size() < 2) {
                    continue;
                }
                List<Load> stationLoads = new ArrayList<>(station.getLoads());
                stationLoads.sort((l1, l2) -> l1.getLoadId().compareTo(l2.getLoadId()));

                for (Load load : stationLoads) {
                    boolean canCarry = false;
                    if (load.getType().equals("Passenger") && train.canCarryPassengers()) {
                        canCarry = true;
                    } else if ((load.getType().equals("Cargo") || load.getType().equals("PerishableCargo"))
                            && train.canCarryCargo()) {
                        canCarry = true;
                    }

                    boolean willReachInTime = true;

                    if (load instanceof PerishableCargo) {
                        PerishableCargo perishable = (PerishableCargo) load;
                        willReachInTime = canReachDestinationInTime(train, load.getDestinationStationId(),
                                perishable.getTicksUntilExpiration());
                    }

                    if (canCarry && train.hasCapacity(load) && train.isStationInRoute(load.getDestinationStationId())
                            && willReachInTime) {
                        train.addLoad(load);
                        station.removeLoad(load);
                    }
                }
            }
        }

        // move train
        for (Train train : trains) {
            if (train.getRoute() == null || train.getRoute().size() < 2) {
                continue;
            }
            String nextStationId = train.getNextStationId();
            Station nextStation = findStationById(nextStationId);
            Track trackToNext = findTrackBetween(train.getStationId(), nextStationId);
            if (trackToNext != null && !trackToNext.isUsable()) {
                train.setPreviousStationId(train.getStationId());
                continue;
            }

            Position destination = nextStation.getPosition();
            Position currentPos = train.getPosition();
            double speed = train.getSpeed();

            if (currentPos.isInBound(destination, speed)) {
                if (nextStation.isFull()) {
                    continue;
                }

                Station currentStation = findStationById(train.getStationId());
                if (currentStation != null) {
                    currentStation.removeTrain(train);
                }

                train.setPosition(destination);
                train.moveToNextStation();
                train.setCurrentTrackId(null);
                nextStation.addTrain(train);

            } else {
                train.setPosition(currentPos.calculateNewPosition(destination, speed));
                train.setCurrentTrackId(trackToNext.getTrackId());
            }
        }

        // damage tracks
        for (Train train : trains) {
            String previousStationId = train.getPreviousStationId();
            String currentStationId = train.getStationId();

            if (previousStationId != null && !previousStationId.equals(currentStationId)) {
                Track usedTrack = findTrackBetween(previousStationId, currentStationId);

                if (usedTrack instanceof BreakableTrack) {
                    BreakableTrack breakableTrack = (BreakableTrack) usedTrack;

                    int totalWeight = train.getCurrentLoadWeight();
                    int damage = 1 + (int) Math.ceil(totalWeight / 1000.0);

                    breakableTrack.decreaseDurability(damage);
                }
            }
        }

        // disembark load
        for (Train train : trains) {
            List<Load> loadsToRemove = new ArrayList<>();
            for (Load load : train.getLoads()) {
                if (load.getDestinationStationId().equals(train.getStationId())) {
                    loadsToRemove.add(load);
                }
            }
            for (Load load : loadsToRemove) {
                train.removeLoad(load);
                loads.remove(load);
            }
        }

        // repair tracks
        for (Track track : tracks) {
            if (track instanceof BreakableTrack) {
                BreakableTrack breakableTrack = (BreakableTrack) track;

                if (breakableTrack.isBroken()) {
                    breakableTrack.repair(1);
                    breakableTrack.updateTrackType(); // ← Check if it reached 10!
                }
            }
        }

        // update tracktype (for tracks that were damaged)
        for (Track track : tracks) {
            if (track instanceof BreakableTrack) {
                BreakableTrack breakableTrack = (BreakableTrack) track;
                breakableTrack.updateTrackType();
            }
        }

        // get rid of perishable cargo
        List<Load> expiredLoads = new ArrayList<>();
        for (Load load : loads) {
            load.decrementTick();
            if (load.isExpired()) {
                expiredLoads.add(load);
            }
        }

        for (Load expiredLoad : expiredLoads) {
            loads.remove(expiredLoad);
            for (Train train : trains) {
                train.removeLoad(expiredLoad);
            }
            for (Station station : stations) {
                station.removeLoad(expiredLoad);
            }
        }
    }

    /**
     * Simulate for the specified number of minutes. You should NOT modify
     * this function.
     */
    public void simulate(int numberOfMinutes) {
        for (int i = 0; i < numberOfMinutes; i++) {
            simulate();
        }
    }

    public void createPassenger(String startStationId, String destStationId, String passengerId) {
        Load load = new Passenger(passengerId, startStationId, destStationId);
        loads.add(load);
        findStationById(startStationId).addLoad(load);
    }

    public void createCargo(String startStationId, String destStationId, String cargoId, int weight) {
        Load load = new Cargo(cargoId, startStationId, destStationId, weight);
        loads.add(load);
        findStationById(startStationId).addLoad(load);
    }

    public void createPerishableCargo(String startStationId, String destStationId, String cargoId, int weight,
            int minsTillPerish) {
        Load load = new PerishableCargo(cargoId, startStationId, destStationId, weight, minsTillPerish);
        loads.add(load);
        findStationById(startStationId).addLoad(load);
    }

    public void createTrack(String trackId, String fromStationId, String toStationId, boolean isBreakable) {
        Track track;
        if (isBreakable) {
            track = new BreakableTrack(trackId, fromStationId, toStationId);
        } else {
            track = new NormalTrack(trackId, fromStationId, toStationId);
        }
        tracks.add(track);
    }

    public void createPassenger(String startStationId, String destStationId, String passengerId, boolean isMechanic) {
        // Todo: Task cii
    }
}
