package unsw.trains.trains;

import java.util.List;

public class CargoTrain extends Train {
    public CargoTrain(String trainId, String stationId, List<String> route, String routeType) {
        super(trainId, "CargoTrain", stationId, route, 3, 5000, routeType);
    }

    public boolean canCarryPassengers() {
        return false;
    }

    public boolean canCarryCargo() {
        return true;
    }

    public double getSpeed() {
        int currentWeight = getCurrentLoadWeight();
        double slowdownPercentage = currentWeight * 0.01;
        return this.getBaseSpeed() * (1.0 - slowdownPercentage / 100.0);
    }
}
