package unsw.trains.trains;

import java.util.List;

public class PassengerTrain extends Train {
    public PassengerTrain(String trainId, String stationId, List<String> route) {
        super(trainId, "PassengerTrain", stationId, route, 2, 3500);
    }
}
