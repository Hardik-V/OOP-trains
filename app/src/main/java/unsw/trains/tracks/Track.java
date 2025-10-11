package unsw.trains.tracks;

public abstract class Track {
    private String trackId;
    private String fromStationId;
    private String toStationId;
    private int durability;

    public Track(String trackId, String fromStationId, String toStationId, int durability) {
        this.trackId = trackId;
        this.fromStationId = fromStationId;
        this.toStationId = toStationId;
        this.durability = durability;
    }

    public String getTrackId() {
        return this.trackId;
    }

    public String getFromStationId() {
        return this.fromStationId;
    }

    public String getToStationId() {
        return this.toStationId;
    }

    public int getDurability() {
        return this.durability;
    }
}
