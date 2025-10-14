package trains;

import java.util.concurrent.TimeUnit;
import java.util.List;

import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.Test;

import unsw.exceptions.InvalidRouteException;
import unsw.response.models.LoadInfoResponse;
import unsw.response.models.TrainInfoResponse;
import unsw.response.models.StationInfoResponse;
import unsw.response.models.TrackInfoResponse;
import unsw.trains.TrainsController;
import unsw.utils.Position;
import unsw.utils.TrackType;

import static org.junit.jupiter.api.Assertions.*;

@Timeout(value = 500, unit = TimeUnit.SECONDS, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
public class MyTests {

    // PassengerTrain should throw InvalidRouteException when given a cyclical route.
    @Test
    public void testInvalidRoutePassengerTrainOnCyclicalRoute() {
        TrainsController controller = new TrainsController();
        controller.createStation("s1", "PassengerStation", 0, 0);
        controller.createStation("s2", "PassengerStation", 10, 0);
        controller.createStation("s3", "PassengerStation", 10, 10);
        controller.createTrack("t1-2", "s1", "s2");
        controller.createTrack("t2-3", "s2", "s3");
        controller.createTrack("t3-1", "s3", "s1");

        assertThrows(InvalidRouteException.class, () -> {
            controller.createTrain("train1", "PassengerTrain", "s1", List.of("s1", "s2", "s3"));
        });
    }

    // CargoTrain should throw InvalidRouteException when given a cyclical route.
    @Test
    public void testInvalidRouteCargoTrainOnCyclicalRoute() {
        TrainsController controller = new TrainsController();
        controller.createStation("s1", "CargoStation", 0, 0);
        controller.createStation("s2", "CargoStation", 10, 0);
        controller.createStation("s3", "CargoStation", 10, 10);
        controller.createTrack("t1-2", "s1", "s2");
        controller.createTrack("t2-3", "s2", "s3");
        controller.createTrack("t3-1", "s3", "s1");

        assertThrows(InvalidRouteException.class, () -> {
            controller.createTrain("train1", "CargoTrain", "s1", List.of("s1", "s2", "s3"));
        });
    }

    // BulletTrain should accept cyclical routes without throwing an exception.
    @Test
    public void testBulletTrainOnCyclicalRoute() {
        TrainsController controller = new TrainsController();
        controller.createStation("s1", "CentralStation", 0, 0);
        controller.createStation("s2", "CentralStation", 10, 0);
        controller.createStation("s3", "CentralStation", 10, 10);
        controller.createTrack("t1-2", "s1", "s2");
        controller.createTrack("t2-3", "s2", "s3");
        controller.createTrack("t3-1", "s3", "s1");

        assertDoesNotThrow(() -> {
            controller.createTrain("train1", "BulletTrain", "s1", List.of("s1", "s2", "s3"));
        });
    }

    // Train should stop exactly at station when inbound.
    @Test
    public void testInboundTrainStopsAtStation() {
        TrainsController controller = new TrainsController();
        controller.createStation("s1", "PassengerStation", 0, 0);
        controller.createStation("s2", "PassengerStation", 3, 0);
        controller.createTrack("t1-2", "s1", "s2");

        assertDoesNotThrow(() -> {
            controller.createTrain("train1", "CargoTrain", "s1", List.of("s1", "s2"));
        });

        controller.simulate();

        TrainInfoResponse trainInfo = controller.getTrainInfo("train1");
        assertEquals(new Position(3, 0), trainInfo.getPosition());
        assertEquals("s2", trainInfo.getLocation());
    }

    // Train with route [s1, s2, s3] reverses at endpoints and travels back and forth.
    @Test
    public void testLinearRouteReversal() {
        TrainsController controller = new TrainsController();
        controller.createStation("s1", "CentralStation", 0, 0);
        controller.createStation("s2", "CentralStation", 2, 0);
        controller.createStation("s3", "CentralStation", 4, 0);
        controller.createTrack("t1-2", "s1", "s2");
        controller.createTrack("t2-3", "s2", "s3");

        assertDoesNotThrow(() -> {
            controller.createTrain("train1", "PassengerTrain", "s1", List.of("s1", "s2", "s3"));
        });

        controller.simulate();
        assertEquals("s2", controller.getTrainInfo("train1").getLocation());

        controller.simulate();
        assertEquals("s3", controller.getTrainInfo("train1").getLocation());

        controller.simulate();
        assertEquals("s2", controller.getTrainInfo("train1").getLocation());

        controller.simulate();
        assertEquals("s1", controller.getTrainInfo("train1").getLocation());
    }

    // Trains move in lexicographical order by ID.
    @Test
    public void testLexicographicalMovementOrder() {
        TrainsController controller = new TrainsController();
        controller.createStation("s1", "PassengerStation", 0, 0);
        controller.createStation("s2", "PassengerStation", 2, 0);
        controller.createTrack("t1-2", "s1", "s2");

        assertDoesNotThrow(() -> {
            controller.createTrain("train-z", "PassengerTrain", "s1", List.of("s1", "s2"));
            controller.createTrain("train-A", "PassengerTrain", "s1", List.of("s1", "s2"));
        });

        controller.simulate();

        assertEquals("s2", controller.getTrainInfo("train-A").getLocation());
        assertEquals("s2", controller.getTrainInfo("train-z").getLocation());
    }

    // PassengerTrain with capacity for 50 passengers (3500kg) picks up all 50.
    @Test
    public void testPassengerWeightIs70kg() {
        TrainsController controller = new TrainsController();
        controller.createStation("s1", "PassengerStation", 0, 0);
        controller.createStation("s2", "PassengerStation", 10, 0);
        controller.createTrack("t1-2", "s1", "s2");

        for (int i = 0; i < 50; i++) {
            controller.createPassenger("s1", "s2", "p" + i);
        }

        assertDoesNotThrow(() -> {
            controller.createTrain("train1", "PassengerTrain", "s1", List.of("s1", "s2"));
        });

        controller.simulate();

        TrainInfoResponse trainInfo = controller.getTrainInfo("train1");
        assertEquals(50, trainInfo.getLoads().size());
    }

    // PassengerTrain only picks up passengers and CargoTrain only picks up cargo.
    @Test
    public void testTrainOnlyPicksUpMatchingLoadType() {
        TrainsController controller = new TrainsController();
        controller.createStation("s1", "CentralStation", 0, 0);
        controller.createStation("s2", "CentralStation", 10, 0);
        controller.createTrack("t1-2", "s1", "s2");

        controller.createPassenger("s1", "s2", "p1");
        controller.createCargo("s1", "s2", "c1", 1000);

        assertDoesNotThrow(() -> {
            controller.createTrain("passengerTrain", "PassengerTrain", "s1", List.of("s1", "s2"));
            controller.createTrain("cargoTrain", "CargoTrain", "s1", List.of("s1", "s2"));
        });

        controller.simulate();

        TrainInfoResponse passengerTrainInfo = controller.getTrainInfo("passengerTrain");
        List<LoadInfoResponse> passengerLoads = passengerTrainInfo.getLoads();
        assertEquals(1, passengerLoads.size());
        assertEquals("Passenger", passengerLoads.get(0).getType());

        TrainInfoResponse cargoTrainInfo = controller.getTrainInfo("cargoTrain");
        List<LoadInfoResponse> cargoLoads = cargoTrainInfo.getLoads();
        assertEquals(1, cargoLoads.size());
        assertEquals("Cargo", cargoLoads.get(0).getType());
    }

    // Train only picks up load if destination is in train's route.
    @Test
    public void testTrainOnlyPicksUpIfDestinationInRoute() {
        TrainsController controller = new TrainsController();
        controller.createStation("s1", "CentralStation", 0, 0);
        controller.createStation("s2", "CentralStation", 5, 0);
        controller.createStation("s3", "CentralStation", 10, 0);
        controller.createTrack("t1-2", "s1", "s2");
        controller.createTrack("t2-3", "s2", "s3");

        controller.createPassenger("s1", "s3", "p1");

        assertDoesNotThrow(() -> {
            controller.createTrain("train1", "PassengerTrain", "s1", List.of("s1", "s2"));
        });

        controller.simulate();

        TrainInfoResponse trainInfo = controller.getTrainInfo("train1");
        StationInfoResponse stationInfo = controller.getStationInfo("s1");

        assertEquals(0, trainInfo.getLoads().size());
        assertEquals(1, stationInfo.getLoads().size());
    }

    // Load disembarks at destination and is removed from system.
    @Test
    public void testLoadDisembarksAtDestination() {
        TrainsController controller = new TrainsController();
        controller.createStation("s1", "PassengerStation", 0, 0);
        controller.createStation("s2", "PassengerStation", 10, 0);
        controller.createTrack("t1-2", "s1", "s2");

        controller.createPassenger("s1", "s2", "p1");

        assertDoesNotThrow(() -> {
            controller.createTrain("train1", "PassengerTrain", "s1", List.of("s1", "s2"));
        });

        controller.simulate();
        assertEquals(1, controller.getTrainInfo("train1").getLoads().size());

        controller.simulate();
        controller.simulate();
        controller.simulate();
        controller.simulate();

        TrainInfoResponse trainInfo = controller.getTrainInfo("train1");
        StationInfoResponse stationInfo = controller.getStationInfo("s2");

        assertEquals(0, trainInfo.getLoads().size());
        assertEquals(0, stationInfo.getLoads().size());
    }

    // Train picks up, moves, and disembarks load in single tick when destination is immediately reachable.
    @Test
    public void testLoadEmbarksAndDisembarksInSameTick() {
        TrainsController controller = new TrainsController();
        controller.createStation("s1", "PassengerStation", 0, 0);
        controller.createStation("s2", "PassengerStation", 2, 0);
        controller.createTrack("t1-2", "s1", "s2");

        controller.createPassenger("s1", "s2", "p1");

        assertDoesNotThrow(() -> {
            controller.createTrain("train1", "PassengerTrain", "s1", List.of("s1", "s2"));
        });

        controller.simulate();

        TrainInfoResponse trainInfo = controller.getTrainInfo("train1");
        StationInfoResponse stationInfo = controller.getStationInfo("s2");

        assertEquals(0, trainInfo.getLoads().size());
        assertEquals(0, stationInfo.getLoads().size());
    }

    // Loads embark in lexicographical order by load ID.
    @Test
    public void testLexicographicalLoadingOrder() {
        TrainsController controller = new TrainsController();
        controller.createStation("s1", "PassengerStation", 0, 0);
        controller.createStation("s2", "PassengerStation", 10, 0);
        controller.createTrack("t1-2", "s1", "s2");

        controller.createPassenger("s1", "s2", "passenger-z");
        controller.createPassenger("s1", "s2", "passenger-A");
        controller.createPassenger("s1", "s2", "passenger-1");

        assertDoesNotThrow(() -> {
            controller.createTrain("train1", "PassengerTrain", "s1", List.of("s1", "s2"));
        });

        controller.simulate();

        TrainInfoResponse trainInfo = controller.getTrainInfo("train1");
        assertEquals(3, trainInfo.getLoads().size());
    }

    // Cargo slows train by 0.01% per kg.
    @Test
    public void testCargoSlowsDownTrain() {
        TrainsController controller = new TrainsController();
        controller.createStation("s1", "CargoStation", 0, 0);
        controller.createStation("s2", "CargoStation", 10, 0);
        controller.createTrack("t1-2", "s1", "s2");

        controller.createCargo("s1", "s2", "c1", 700);

        assertDoesNotThrow(() -> {
            controller.createTrain("train1", "CargoTrain", "s1", List.of("s1", "s2"));
        });

        controller.simulate();

        TrainInfoResponse afterPickup = controller.getTrainInfo("train1");
        assertEquals(1, afterPickup.getLoads().size());

        Position posBefore = afterPickup.getPosition();
        controller.simulate();

        TrainInfoResponse afterMove = controller.getTrainInfo("train1");
        Position posAfter = afterMove.getPosition();

        double distanceMoved = posBefore.distance(posAfter);
        assertTrue(distanceMoved < 3.0 && distanceMoved > 2.7);
    }

    // Train speed recalculates to full speed after cargo disembarks.
    @Test
    public void testSpeedRecalculatesAfterCargoRemoved() {
        TrainsController controller = new TrainsController();
        controller.createStation("s1", "CargoStation", 0, 0);
        controller.createStation("s2", "CargoStation", 3, 0);
        controller.createStation("s3", "CargoStation", 6, 0);
        controller.createTrack("t1-2", "s1", "s2");
        controller.createTrack("t2-3", "s2", "s3");

        controller.createCargo("s1", "s2", "c1", 1000);

        assertDoesNotThrow(() -> {
            controller.createTrain("train1", "CargoTrain", "s1", List.of("s1", "s2", "s3"));
        });

        controller.simulate();
        controller.simulate();

        TrainInfoResponse afterDisembark = controller.getTrainInfo("train1");
        assertEquals(0, afterDisembark.getLoads().size());

        Position posBefore = afterDisembark.getPosition();
        controller.simulate();

        TrainInfoResponse afterMove = controller.getTrainInfo("train1");
        Position posAfter = afterMove.getPosition();

        double distanceMoved = posBefore.distance(posAfter);
        assertEquals(3.0, distanceMoved, 0.01);
    }

    // Perishable cargo expires after specified ticks and is removed from system.
    @Test
    public void testPerishableCargoExpires() {
        TrainsController controller = new TrainsController();
        controller.createStation("s1", "CargoStation", 0, 0);
        controller.createStation("s2", "CargoStation", 10, 0);

        controller.createPerishableCargo("s1", "s2", "pc1", 500, 2);

        StationInfoResponse initialInfo = controller.getStationInfo("s1");
        assertEquals(1, initialInfo.getLoads().size());

        controller.simulate();
        StationInfoResponse afterTick1 = controller.getStationInfo("s1");
        assertEquals(1, afterTick1.getLoads().size());

        controller.simulate();
        StationInfoResponse afterTick2 = controller.getStationInfo("s1");
        assertEquals(1, afterTick2.getLoads().size());

        controller.simulate();
        StationInfoResponse afterTick3 = controller.getStationInfo("s1");
        assertEquals(0, afterTick3.getLoads().size());
    }

    // PerishableCargo has correct type in LoadInfoResponse.
    @Test
    public void testPerishableCargoTypeIsCorrect() {
        TrainsController controller = new TrainsController();
        controller.createStation("s1", "CargoStation", 0, 0);
        controller.createStation("s2", "CargoStation", 10, 0);

        controller.createPerishableCargo("s1", "s2", "pc1", 500, 10);

        StationInfoResponse stationInfo = controller.getStationInfo("s1");
        List<LoadInfoResponse> loads = stationInfo.getLoads();

        assertEquals(1, loads.size());
        assertEquals("PerishableCargo", loads.get(0).getType());
    }

    // Train does not embark perishable cargo if cannot reach destination before expiration.
    @Test
    public void testTrainOnlyEmbarksPerishableIfCanReachInTime() {
        TrainsController controller = new TrainsController();
        controller.createStation("s1", "CargoStation", 0, 0);
        controller.createStation("s2", "CargoStation", 10, 0);
        controller.createTrack("t1-2", "s1", "s2");

        controller.createPerishableCargo("s1", "s2", "pc1", 500, 3);

        assertDoesNotThrow(() -> {
            controller.createTrain("train1", "CargoTrain", "s1", List.of("s1", "s2"));
        });

        controller.simulate();

        TrainInfoResponse trainInfo = controller.getTrainInfo("train1");
        assertEquals(0, trainInfo.getLoads().size());
    }

    // Train embarks perishable cargo if it can reach destination before expiration.
    @Test
    public void testTrainEmbarksPerishableIfCanReachInTime() {
        TrainsController controller = new TrainsController();
        controller.createStation("s1", "CargoStation", 0, 0);
        controller.createStation("s2", "CargoStation", 6, 0);
        controller.createTrack("t1-2", "s1", "s2");

        controller.createPerishableCargo("s1", "s2", "pc1", 500, 5);

        assertDoesNotThrow(() -> {
            controller.createTrain("train1", "CargoTrain", "s1", List.of("s1", "s2"));
        });

        controller.simulate();

        TrainInfoResponse trainInfo = controller.getTrainInfo("train1");
        assertEquals(1, trainInfo.getLoads().size());
    }

    // Perishable cargo expires while on train and is removed from system.
    @Test
    public void testPerishableCargoExpiresOnTrain() {
        TrainsController controller = new TrainsController();
        controller.createStation("s1", "CargoStation", 0, 0);
        controller.createStation("s2", "CargoStation", 9, 0);
        controller.createTrack("t1-2", "s1", "s2");

        controller.createPerishableCargo("s1", "s2", "pc1", 500, 3);

        assertDoesNotThrow(() -> {
            controller.createTrain("train1", "CargoTrain", "s1", List.of("s1", "s2"));
        });

        controller.simulate();
        assertEquals(1, controller.getTrainInfo("train1").getLoads().size());

        controller.simulate();
        assertEquals(1, controller.getTrainInfo("train1").getLoads().size());

        controller.simulate();
        assertEquals(1, controller.getTrainInfo("train1").getLoads().size());

        controller.simulate();
        TrainInfoResponse finalInfo = controller.getTrainInfo("train1");
        assertEquals(0, finalInfo.getLoads().size());
    }

    // Only first train in lexicographical order picks up load when multiple trains compete.
    @Test
    public void testMultipleTrainsCompetingForSameLoad() {
        TrainsController controller = new TrainsController();
        controller.createStation("s1", "CentralStation", 0, 0);
        controller.createStation("s2", "CentralStation", 10, 0);
        controller.createTrack("t1-2", "s1", "s2");

        controller.createPassenger("s1", "s2", "p1");

        assertDoesNotThrow(() -> {
            controller.createTrain("train-z", "PassengerTrain", "s1", List.of("s1", "s2"));
            controller.createTrain("train-A", "PassengerTrain", "s1", List.of("s1", "s2"));
        });

        controller.simulate();

        TrainInfoResponse trainAInfo = controller.getTrainInfo("train-A");
        TrainInfoResponse trainZInfo = controller.getTrainInfo("train-z");

        int totalLoads = trainAInfo.getLoads().size() + trainZInfo.getLoads().size();
        assertEquals(1, totalLoads);
        assertEquals(1, trainAInfo.getLoads().size());
    }

    // Heavy cargo at max capacity causes 50% slowdown.
    @Test
    public void testVeryHeavyCargoSlowdown() {
        TrainsController controller = new TrainsController();
        controller.createStation("s1", "CargoStation", 0, 0);
        controller.createStation("s2", "CargoStation", 10, 0);
        controller.createTrack("t1-2", "s1", "s2");

        controller.createCargo("s1", "s2", "c1", 5000);

        assertDoesNotThrow(() -> {
            controller.createTrain("train1", "CargoTrain", "s1", List.of("s1", "s2"));
        });

        controller.simulate();

        TrainInfoResponse afterPickup = controller.getTrainInfo("train1");
        Position posBefore = afterPickup.getPosition();

        controller.simulate();

        TrainInfoResponse afterMove = controller.getTrainInfo("train1");
        Position posAfter = afterMove.getPosition();

        double distanceMoved = posBefore.distance(posAfter);
        assertEquals(1.5, distanceMoved, 0.01);
    }

    // Test damage calculation with heavy cargo
    @Test
    public void testTrackDamageWithHeavyLoad() {
        TrainsController controller = new TrainsController();
        controller.createStation("s1", "CargoStation", 0, 0);
        controller.createStation("s2", "CargoStation", 2, 0);
        controller.createTrack("t1", "s1", "s2", true);

        controller.createCargo("s1", "s2", "c1", 2500);

        assertDoesNotThrow(() -> {
            controller.createTrain("train1", "CargoTrain", "s1", List.of("s1", "s2"));
        });

        controller.simulate();

        TrackInfoResponse trackInfo = controller.getTrackInfo("t1");
        assertEquals(6, trackInfo.getDurability()); // 10 - 4 = 6
        assertEquals(TrackType.UNBROKEN, trackInfo.getType());
    }

    // Test track breaking at zero durability
    @Test
    public void testTrackBreaksAtZeroDurability() {
        TrainsController controller = new TrainsController();
        controller.createStation("s1", "CargoStation", 0, 0);
        controller.createStation("s2", "CargoStation", 1, 0);
        controller.createStation("s3", "CargoStation", 2, 0);
        controller.createTrack("t1", "s1", "s2", true);
        controller.createTrack("t2", "s2", "s3", false);

        controller.createCargo("s1", "s2", "c1", 5000);
        controller.createCargo("s1", "s2", "c2", 5000);

        assertDoesNotThrow(() -> {
            controller.createTrain("train1", "CargoTrain", "s1", List.of("s1", "s2", "s3"));
            controller.createTrain("train2", "CargoTrain", "s1", List.of("s1", "s2", "s3"));
        });

        controller.simulate();

        assertEquals(0, controller.getTrackInfo("t1").getDurability());
        assertEquals(TrackType.BROKEN, controller.getTrackInfo("t1").getType());
    }

    // Test broken track auto-repairs
    @Test
    public void testBrokenTrackAutoRepairs() {
        TrainsController controller = new TrainsController();
        controller.createStation("s1", "CargoStation", 0, 0);
        controller.createStation("s2", "CargoStation", 1, 0);
        controller.createTrack("t1", "s1", "s2", true);

        controller.createCargo("s1", "s2", "c1", 5000);
        controller.createCargo("s1", "s2", "c2", 5000);

        assertDoesNotThrow(() -> {
            controller.createTrain("train1", "CargoTrain", "s1", List.of("s1", "s2"));
            controller.createTrain("train2", "CargoTrain", "s1", List.of("s1", "s2"));
        });

        controller.simulate();
        assertEquals(0, controller.getTrackInfo("t1").getDurability());
        assertEquals(TrackType.BROKEN, controller.getTrackInfo("t1").getType());

        // Auto-repair
        controller.simulate();
        assertEquals(1, controller.getTrackInfo("t1").getDurability());
        assertEquals(TrackType.BROKEN, controller.getTrackInfo("t1").getType());

        controller.simulate();
        assertEquals(2, controller.getTrackInfo("t1").getDurability());
        assertEquals(TrackType.BROKEN, controller.getTrackInfo("t1").getType());
    }

    // Test track becomes UNBROKEN at 10 durability
    @Test
    public void testTrackBecomesUnbrokenAt10Durability() {
        TrainsController controller = new TrainsController();
        controller.createStation("s1", "CargoStation", 0, 0);
        controller.createStation("s2", "CargoStation", 1, 0);
        controller.createStation("s3", "CargoStation", 2, 0);
        controller.createTrack("t1", "s1", "s2", true);
        controller.createTrack("t2", "s2", "s3", false);

        controller.createCargo("s1", "s2", "c1", 5000);
        controller.createCargo("s1", "s2", "c2", 5000);

        assertDoesNotThrow(() -> {
            controller.createTrain("train1", "CargoTrain", "s1", List.of("s1", "s2", "s3"));
            controller.createTrain("train2", "CargoTrain", "s1", List.of("s1", "s2", "s3"));
        });

        controller.simulate();
        assertEquals(0, controller.getTrackInfo("t1").getDurability());
        assertEquals(TrackType.BROKEN, controller.getTrackInfo("t1").getType());

        // Repair to 10
        for (int i = 0; i < 10; i++) {
            controller.simulate();
        }

        TrackInfoResponse trackInfo = controller.getTrackInfo("t1");
        assertEquals(10, trackInfo.getDurability());
        assertEquals(TrackType.UNBROKEN, trackInfo.getType());
    }

    // Test train cannot move on broken track
    @Test
    public void testTrainOnBrokenTrackCannotMove() {
        TrainsController controller = new TrainsController();
        controller.createStation("s1", "CargoStation", 0, 0);
        controller.createStation("s2", "CargoStation", 1, 0);
        controller.createTrack("t1", "s1", "s2", true);

        controller.createCargo("s1", "s2", "c1", 5000);
        controller.createCargo("s1", "s2", "c2", 5000);

        assertDoesNotThrow(() -> {
            controller.createTrain("train1", "CargoTrain", "s1", List.of("s1", "s2"));
            controller.createTrain("train2", "CargoTrain", "s1", List.of("s1", "s2"));
        });

        controller.simulate();
        assertEquals("s2", controller.getTrainInfo("train1").getLocation());
        assertEquals(TrackType.BROKEN, controller.getTrackInfo("t1").getType());

        Position train1PosAtS2 = controller.getTrainInfo("train1").getPosition();

        // Try to move back - blocked!
        controller.simulate();
        TrainInfoResponse train1Info = controller.getTrainInfo("train1");
        assertEquals("s2", train1Info.getLocation());
        assertEquals(train1PosAtS2, train1Info.getPosition());
    }

}
