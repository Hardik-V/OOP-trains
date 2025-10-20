package unsw.trains.stations;

import java.util.ArrayList;
import java.util.List;

import unsw.trains.loads.Load;
import unsw.trains.trains.Train;
import unsw.utils.Position;

public abstract class Station {
    private String stationId;
    private Position position;
    private int maxTrains;
    private ArrayList<Train> trains;
    private ArrayList<Load> loads;

    public Station(String stationId, double x, double y, int maxTrains) {
        this.stationId = stationId;
        this.position = new Position(x, y);
        this.maxTrains = maxTrains;
        this.trains = new ArrayList<Train>();
        this.loads = new ArrayList<Load>();
    }

    public String getStationId() {
        return this.stationId;
    }

    public Position getPosition() {
        return this.position;
    }

    public int getMaxTrains() {
        return this.maxTrains;
    }

    public List<Train> getTrains() {
        return this.trains;
    }

    public boolean isFull() {
        return trains.size() >= maxTrains;
    }

    public void addTrain(Train train) {
        if (!isFull()) {
            trains.add(train);
        }
    }

    public void removeTrain(Train train) {
        trains.remove(train);
    }

    public List<Load> getLoads() {
        return loads;
    }

    public void addLoad(Load load) {
        loads.add(load);
    }

    public void removeLoad(Load load) {
        loads.remove(load);
    }

    public abstract boolean canStorePassengers();

    public abstract boolean canStoreCargo();
}
