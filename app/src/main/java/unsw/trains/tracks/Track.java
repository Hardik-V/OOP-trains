package unsw.trains.tracks;

import unsw.utils.TrackType;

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

    public void setDurability(int durability) {
        this.durability = durability;
    }

    public abstract TrackType getTrackType();

    public abstract boolean isUsable();
}
