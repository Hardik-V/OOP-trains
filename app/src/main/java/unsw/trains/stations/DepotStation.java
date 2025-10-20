package unsw.trains.stations;

public class DepotStation extends Station {
    public DepotStation(String id, double x, double y) {
        super(id, x, y, 4);
    }

    public boolean canStorePassengers() {
        return false;
    }

    public boolean canStoreCargo() {
        return false;
    }
}
