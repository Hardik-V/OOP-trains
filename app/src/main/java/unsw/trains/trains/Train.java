package unsw.trains.trains;

import java.util.ArrayList;
import java.util.List;

import unsw.trains.loads.Load;
import unsw.utils.Position;

public abstract class Train implements Comparable<Train> {
    private String trainId;
    private String type;
    private String currentStationId;
    private List<String> route;
    private Position position;
    private double baseSpeed;
    private int maxCapacity;
    private String routeType;
    private int routeIndex;
    private boolean forward = true;
    private ArrayList<Load> loads;
    private String previousStationId;
    private String currentTrackId;

    public Train(String trainId, String type, String stationId, List<String> route, double baseSpeed, int maxCapacity,
            String routeType) {
        this.trainId = trainId;
        this.type = type;
        this.currentStationId = stationId;
        this.route = route;
        this.position = null;
        this.baseSpeed = baseSpeed;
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
        this.loads = new ArrayList<>();
        this.previousStationId = stationId;
        this.currentTrackId = null;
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

    public double getBaseSpeed() {
        return this.baseSpeed;
    }

    public double getSpeed() {
        return this.baseSpeed;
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

        if (route == null || route.size() < 2) {
            return currentStationId;
        }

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

        previousStationId = currentStationId;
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

    public List<Load> getLoads() {
        return loads;
    }

    public void addLoad(Load load) {
        loads.add(load);
    }

    public void removeLoad(Load load) {
        loads.remove(load);
    }

    public int getCurrentLoadWeight() {
        int totalWeight = 0;
        for (Load load : loads) {
            totalWeight += load.getWeight();
        }
        return totalWeight;
    }

    public boolean hasCapacity(Load load) {
        return (getCurrentLoadWeight() + load.getWeight()) <= maxCapacity;
    }

    public abstract boolean canCarryPassengers();

    public abstract boolean canCarryCargo();

    public boolean isStationInRoute(String stationId) {
        for (String station : route) {
            if (station.equals(stationId)) {
                return true;
            }
        }
        return false;
    }

    public List<String> getExtendedRoute() {
        List<String> extended = new ArrayList<>();
        if (route == null || route.isEmpty()) {
            return extended;
        }
        if (isCyclicalRoute()) {
            for (int i = 0; i < route.size(); i++) {
                int index = (routeIndex + i) % route.size();
                extended.add(route.get(index));
            }
            extended.add(route.get(routeIndex));
        } else {
            int index = routeIndex;
            boolean tempForward = isMovingForward();
            extended.add(route.get(index));
            int maxStations = route.size() * 2;
            for (int i = 0; i < maxStations; i++) {
                if (tempForward) {
                    if (index == route.size() - 1) {
                        tempForward = false;
                        index--;
                    } else {
                        index++;
                    }
                } else {
                    if (index == 0) {
                        tempForward = true;
                        index++;
                    } else {
                        index--;
                    }
                }
                extended.add(route.get(index));
            }
        }
        return extended;
    }

    public String getPreviousStationId() {
        return previousStationId;
    }

    public void setPreviousStationId(String stationId) {
        this.previousStationId = stationId;
    }

    public String getCurrentTrackId() {
        return currentTrackId;
    }

    public void setCurrentTrackId(String trackId) {
        this.currentTrackId = trackId;
    }
}
