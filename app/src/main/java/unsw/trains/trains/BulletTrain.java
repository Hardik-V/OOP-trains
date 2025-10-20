package unsw.trains.trains;

import java.util.List;

public class BulletTrain extends Train {
    public BulletTrain(String trainId, String stationId, List<String> route, String routeType) {
        super(trainId, "BulletTrain", stationId, route, 5, 5000, routeType);
    }

    public boolean canCarryPassengers() {
        return true;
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
