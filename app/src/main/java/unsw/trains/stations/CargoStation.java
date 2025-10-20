package unsw.trains.stations;

public class CargoStation extends Station {
    public CargoStation(String id, double x, double y) {
        super(id, x, y, 4);
    }

    public boolean canStorePassengers() {
        return false;
    }

    public boolean canStoreCargo() {
        return true;
    }
}
