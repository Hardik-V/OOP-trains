package unsw.trains.trains;

import java.util.List;
import unsw.utils.Position;

public abstract class Train {
    private String trainId;
    private String type;
    private String currentStationId;
    private List<String> route;
    private Position position;
    private double speed;
    private int maxCapacity;

    public Train(String trainId, String type, String stationId, List<String> route, double speed, int maxCapacity) {
        this.trainId = trainId;
        this.type = type;
        this.currentStationId = stationId;
        this.route = route;
        this.position = null;
        this.speed = speed;
        this.maxCapacity = maxCapacity;
    }

    public String getTrainId() {
        return this.trainId;
    }

    public String getType() {
        return this.type;
    }

    public String getStationId() {
        return this.currentStationId;
    }

    public List<String> getRoute() {
        return this.route;
    }

    public void setPosition(Position position) {
        this.position = position;
    }

    public Position getPosition() {
        return position;
    }

    public double getSpeed() {
        return this.speed;
    }

    public int getMaxCapacityKg() {
        return this.maxCapacity;
    }

}
