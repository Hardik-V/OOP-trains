package unsw.trains.loads;

public class PerishableCargo extends Cargo {
    private int ticksUntilExpiration;

    public PerishableCargo(String cargoId, String startStationId, String destStationId, int weight,
            int minsTillPerish) {
        super(cargoId, startStationId, destStationId, weight);
        this.ticksUntilExpiration = minsTillPerish;
    }

    public String getType() {
        return "PerishableCargo";
    }

    public int getTicksUntilExpiration() {
        return ticksUntilExpiration;
    }

    public void decrementTick() {
        ticksUntilExpiration--;
    }

    public boolean isExpired() {
        return ticksUntilExpiration <= 0;
    }
}
