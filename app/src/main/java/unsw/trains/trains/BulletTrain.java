package unsw.trains.trains;

import java.util.List;

public class BulletTrain extends Train {
    public BulletTrain(String trainId, String stationId, List<String> route, String routeType) {
        super(trainId, "BulletTrain", stationId, route, 5, 5000, routeType);
    }
}
