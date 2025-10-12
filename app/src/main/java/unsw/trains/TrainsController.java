package unsw.trains;

import java.util.ArrayList;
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

    private String getRouteType(List<String> route) {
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
            train = new PassengerTrain(trainId, stationId, route);
            break;
        case "CargoTrain":
            train = new CargoTrain(trainId, stationId, route);
            break;
        case "BulletTrain":
            train = new BulletTrain(trainId, stationId, route);
            break;
        default:
            return;
        }

        if (station != null) {
            train.setPosition(station.getPosition());
        }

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
        // Todo: Task avii
        return null;
    }

    public StationInfoResponse getStationInfo(String stationId) {
        // Todo: Task aviii
        return null;
    }

    public TrackInfoResponse getTrackInfo(String trackId) {
        // Todo: Task aix
        return null;
    }

    public void simulate() {
        // Todo: Task bi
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
