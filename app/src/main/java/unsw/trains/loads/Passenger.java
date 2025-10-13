package unsw.trains.loads;

public class Passenger extends Load {
    public Passenger(String passengerId, String startStationId, String destStationId) {
        super(passengerId, "Passenger", startStationId, destStationId, 70);
    }
}
