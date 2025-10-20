package unsw.trains.stations;

public class PassengerStation extends Station {
    public PassengerStation(String id, double x, double y) {
        super(id, x, y, 2);
    }

    public boolean canStorePassengers() {
        return true;
    }

    public boolean canStoreCargo() {
        return false;
    }
}
