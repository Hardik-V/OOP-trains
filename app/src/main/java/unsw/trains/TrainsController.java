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

/**
 * The controller for the Trains system.
 *
 * The method signatures here are provided for you. Do NOT change the method signatures.
 */
public class TrainsController {
    private ArrayList<Station> stations;
    private ArrayList<Track> tracks;

    public TrainsController() {
        this.stations = new ArrayList<>();
        this.tracks = new ArrayList<>();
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
        // Todo: Task aiii
    }

    public List<String> listStationIds() {
        // Todo: Task aiv
        return new ArrayList<>();
    }

    public List<String> listTrackIds() {
        // Todo: Task av
        return new ArrayList<>();
    }

    public List<String> listTrainIds() {
        // Todo: Task avi
        return new ArrayList<>();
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
