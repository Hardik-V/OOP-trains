package unsw.trains.tracks;

public class NormalTrack extends Track {
    public NormalTrack(String trackId, String fromStationId, String toStationId) {
        super(trackId, fromStationId, toStationId, 10);
    }
}
