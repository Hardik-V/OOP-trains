package unsw.trains.loads;

public abstract class Load {
    private String loadId;
    private String type;
    private String currentStationId;
    private String destinationStationId;
    private int weight;

    public Load(String loadId, String type, String currentStationId, String destinationStationId, int weight) {
        this.loadId = loadId;
        this.type = type;
        this.currentStationId = currentStationId;
        this.destinationStationId = destinationStationId;
        this.weight = weight;
    }

    public String getLoadId() {
        return loadId;
    }

    public String getType() {
        return type;
    }

    public String getCurrentStationId() {
        return currentStationId;
    }

    public String getDestinationStationId() {
        return destinationStationId;
    }

    public int getWeight() {
        return weight;
    }

    public void setCurrentStationId(String stationId) {
        this.currentStationId = stationId;
    }

    public boolean isExpired() {
        return false;
    }

    public void decrementTick() {
        return;
    }
}
