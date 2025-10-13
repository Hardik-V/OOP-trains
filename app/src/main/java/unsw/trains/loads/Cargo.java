package unsw.trains.loads;

public class Cargo extends Load {
    public Cargo(String cargoId, String startStationId, String destStationId, int weight) {
        super(cargoId, "Cargo", startStationId, destStationId, weight);
    }
}
