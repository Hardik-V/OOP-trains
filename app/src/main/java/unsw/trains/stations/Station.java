package unsw.trains.stations;

import unsw.utils.Position;

public abstract class Station {
    private String id;
    private Position position;
    private int maxTrains;

    public Station(String id, double x, double y, int maxTrains) {
        this.id = id;
        this.position = new Position(x, y);
        this.maxTrains = maxTrains;
    }

    public String getId() {
        return this.id;
    }

    public Position getPosition() {
        return this.position;
    }

    public int getMaxTrains() {
        return this.maxTrains;
    }

}
