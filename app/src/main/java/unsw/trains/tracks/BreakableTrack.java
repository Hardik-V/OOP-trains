package unsw.trains.tracks;

import unsw.utils.TrackType;

public class BreakableTrack extends Track {
    private TrackType trackType;

    public BreakableTrack(String trackId, String fromStationId, String toStationId) {
        super(trackId, fromStationId, toStationId, 10);
        this.trackType = TrackType.UNBROKEN;
    }

    public TrackType getTrackType() {
        return this.trackType;
    }

    public boolean isUsable() {
        return this.trackType != TrackType.BROKEN;
    }

    public void repair(int amount) {
        int newDurability = getDurability() + amount;
        if (newDurability > 10) {
            newDurability = 10;
        }
        setDurability(newDurability);
    }

    public void decreaseDurability(int amount) {
        int newDurability = getDurability() - amount;
        if (newDurability < 0) {
            newDurability = 0;
        }
        setDurability(newDurability);
    }

    public void updateTrackType() {
        if (getDurability() <= 0) {
            this.trackType = TrackType.BROKEN;
        } else if (getDurability() >= 10) {
            this.trackType = TrackType.UNBROKEN;
        }
    }

    public boolean isBroken() {
        return this.trackType == TrackType.BROKEN;
    }
}
