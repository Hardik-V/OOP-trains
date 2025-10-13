package unsw.trains.trains;

import java.util.List;
import unsw.utils.Position;

public abstract class Train implements Comparable<Train> {
    private String trainId;
    private String type;
    private String currentStationId;
    private List<String> route;
    private Position position;
    private double speed;
    private int maxCapacity;
    private String routeType;
    private int routeIndex;
    private boolean forward = true;

    public Train(String trainId, String type, String stationId, List<String> route, double speed, int maxCapacity,
            String routeType) {
        this.trainId = trainId;
        this.type = type;
        this.currentStationId = stationId;
        this.route = route;
        this.position = null;
        this.speed = speed;
        this.maxCapacity = maxCapacity;
        this.routeType = routeType;
        this.routeIndex = -1;
        for (int i = 0; i < route.size(); i++) {
            if (route.get(i).equals(stationId)) {
                this.routeIndex = i;
                break;
            }
        }
        this.forward = true;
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

    public String getRouteType() {
        return this.routeType;
    }

    public int getRouteIndex() {
        return this.routeIndex;
    }

    public boolean isCyclicalRoute() {
        return this.routeType.equals("cyclical");
    }

    public boolean isMovingForward() {
        return this.forward;
    }

    public void setDirection(boolean d) {
        this.forward = d;
    }

    public String getNextStationId() {
        if (isCyclicalRoute()) {
            return route.get((routeIndex + 1) % route.size());
        } else {
            if (isMovingForward()) {
                if (this.routeIndex == route.size() - 1) {
                    return route.get(routeIndex - 1);
                }
                return route.get(routeIndex + 1);
            } else {
                if (this.routeIndex == 0) {
                    return route.get(routeIndex + 1);
                }
                return route.get(routeIndex - 1);
            }
        }
    }

    public void moveToNextStation() {
        if (isCyclicalRoute()) {
            routeIndex = (routeIndex + 1) % route.size();
        } else {
            if (isMovingForward()) {
                if (this.routeIndex == route.size() - 1) {
                    setDirection(false);
                    routeIndex -= 1;
                } else {
                    routeIndex += 1;
                }
            } else {
                if (this.routeIndex == 0) {
                    setDirection(true);
                    routeIndex += 1;
                } else {
                    routeIndex -= 1;
                }
            }
        }
        currentStationId = route.get(routeIndex);
    }

    public void setCurrentStationId(String stationId) {
        this.currentStationId = stationId;
    }

    public int compareTo(Train other) {
        return this.trainId.compareTo(other.trainId);
    }
}
