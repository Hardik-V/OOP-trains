package unsw.trains;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import unsw.exceptions.InvalidRouteException;
import unsw.response.models.*;
import unsw.trains.stations.CargoStation;
import unsw.trains.stations.CentralStation;
import unsw.trains.stations.DepotStation;
import unsw.trains.stations.PassengerStation;
import unsw.trains.stations.Station;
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

    public TrainsController() {
        this.stations = new ArrayList<>();
        this.tracks = new ArrayList<>();
        this.trains = new ArrayList<>();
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
        // Todo: add support for other tracks
        tracks.add(track);

    }

    public void createTrain(String trainId, String type, String stationId, List<String> route)
            throws InvalidRouteException {
        Station station = findStationById(stationId);
        if (station != null && station.isFull()) {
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
        String location = train.getStationId();
        String type = train.getType();
        Position position = train.getPosition();

        return new TrainInfoResponse(trainId, location, type, position);
    }

    public StationInfoResponse getStationInfo(String stationId) {
        Station station = findStationById(stationId);
        String type = station.getClass().getSimpleName();
        Position position = station.getPosition();

        List<TrainInfoResponse> trainInfos = new ArrayList<>();
        for (Train train : station.getTrains()) {
            TrainInfoResponse trainInfo = new TrainInfoResponse(train.getTrainId(), train.getStationId(),
                    train.getType(), train.getPosition());
            trainInfos.add(trainInfo);
        }
        return new StationInfoResponse(stationId, type, position, trainInfos);
    }

    public TrackInfoResponse getTrackInfo(String trackId) {
        Track track = findTrackById(trackId);
        String fromStationId = track.getFromStationId();
        String toStationId = track.getToStationId();
        TrackType type = TrackType.NORMAL;
        int durability = 10;

        return new TrackInfoResponse(trackId, fromStationId, toStationId, type, durability);
    }

    public void simulate() {
        Collections.sort(trains);
        for (Train train : trains) {
            Position destination = findStationById(train.getNextStationId()).getPosition();
            Position currentPos = train.getPosition();
            double speed = train.getSpeed();

            if (currentPos.isInBound(destination, speed)) {
                Station oldStation = findStationById(train.getStationId());
                if (oldStation != null) {
                    oldStation.removeTrain(train);
                }
                train.setPosition(destination);
                train.moveToNextStation();

                Station newStation = findStationById(train.getStationId());
                if (newStation != null) {
                    newStation.addTrain(train);
                }
            } else {
                train.setPosition(currentPos.calculateNewPosition(destination, speed));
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
        // Todo: Task bii
    }

    public void createCargo(String startStationId, String destStationId, String cargoId, int weight) {
        // Todo: Task bii
    }

    public void createPerishableCargo(String startStationId, String destStationId, String cargoId, int weight,
            int minsTillPerish) {
        // Todo: Task biii
    }

    public void createTrack(String trackId, String fromStationId, String toStationId, boolean isBreakable) {
        // Todo: Task ci
    }

    public void createPassenger(String startStationId, String destStationId, String passengerId, boolean isMechanic) {
        // Todo: Task cii
    }
}
