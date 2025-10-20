package unsw.trains.tracks;

import unsw.utils.TrackType;

public class NormalTrack extends Track {
    public NormalTrack(String trackId, String fromStationId, String toStationId) {
        super(trackId, fromStationId, toStationId, 10);
    }

    public TrackType getTrackType() {
        return TrackType.NORMAL;
    }

    public boolean isUsable() {
        return true;
    }

    public int getDurability() {
        return 10;
    }
}
