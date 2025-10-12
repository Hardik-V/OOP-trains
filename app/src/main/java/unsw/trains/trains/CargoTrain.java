package unsw.trains.trains;

import java.util.List;

public class CargoTrain extends Train {
    public CargoTrain(String trainId, String stationId, List<String> route) {
        super(trainId, "CargoTrain", stationId, route, 3, 5000);
    }
}
