package strategie;

import enumerations.EDirection;
import modele.Drone;
import modele.Perimetre;
import modele.Position3D;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.fail;

public class TestStrategieDeplacementDrone {

    private static final Perimetre PERIMETRE = new Perimetre(0, 10, 0, 10, 0, 5);

    @Test
    public void deplacementHorizontalConserveAltitudeEtOrienteLeDrone() {
        Drone drone = droneEnVol(2, 3, 4);

        drone.deplacerHorizontalement(3, 0);
        drone.deplacerHorizontalement(0, -1);

        assertEquals(new Position3D(5, 2, 4), drone.getPosition());
        assertEquals(EDirection.NORTH, drone.getSens());
    }

    @Test
    public void deplacementDiagonalModifieLesTroisAxes() {
        Drone drone = droneEnVol(2, 3, 2);

        drone.deplacerDiagonalement(1, 1, 1);

        assertEquals(new Position3D(3, 4, 3), drone.getPosition());
    }

    @Test
    public void deplacementDiagonalAccepteLesDeuxSens() {
        Drone drone = droneEnVol(5, 5, 1);

        drone.deplacerDiagonalement(-2, 2, -1);

        assertEquals(new Position3D(3, 7, 0), drone.getPosition());
    }

    @Test
    public void sortieDuPerimetreEstRefuseeSansDeplacerLeDrone() {
        Drone drone = droneEnVol(9, 5, 2);
        Position3D avant = drone.getPosition();

        try {
            drone.deplacerHorizontalement(2, 0);
            fail("Une sortie du périmètre doit être refusée");
        } catch (IllegalArgumentException attendue) {
            assertEquals(avant, drone.getPosition());
        }
    }

    @Test(expected = IllegalStateException.class)
    public void deplacementAuSolEstRefuse() {
        Drone drone = new Drone(new Position3D(2, 3, 0), PERIMETRE, EDirection.NORTH);

        drone.deplacerHorizontalement(1, 0);
    }

    @Test(expected = IllegalArgumentException.class)
    public void deplacementDiagonalSansChangementDAltitudeEstRefuse() {
        droneEnVol(2, 3, 1).deplacerDiagonalement(1, 1, 0);
    }

    @Test
    public void deplacementDiagonalHorsLimiteEnZEstRefuseSansBouger() {
        Drone drone = droneEnVol(5, 5, 5);
        Position3D avant = drone.getPosition();

        try {
            drone.deplacerDiagonalement(1, 1, 1);
            fail("Une sortie du périmètre en altitude doit être refusée");
        } catch (IllegalArgumentException attendue) {
            assertEquals(avant, drone.getPosition());
        }
    }

    @Test
    public void depassementEntierEstRefuseSansDeplacerLeDrone() {
        Perimetre perimetre = new Perimetre(Integer.MAX_VALUE - 1, Integer.MAX_VALUE,
                0, 1, 0, 2);
        Drone drone = new Drone(new Position3D(Integer.MAX_VALUE, 0, 1), perimetre, EDirection.NORTH);

        try {
            drone.deplacerHorizontalement(1, 0);
            fail("Un dépassement de coordonnées doit être refusé");
        } catch (IllegalArgumentException attendue) {
            assertEquals(new Position3D(Integer.MAX_VALUE, 0, 1), drone.getPosition());
        }
    }

    @Test
    public void deplacementDiagonalSansChangementEnXOuEnYEstRefuse() {
        Drone drone = droneEnVol(5, 5, 2);
        StrategieDeplacementDrone strategie = new StrategieDeplacementDrone();

        for (int[] delta : new int[][] {{0, 1, 1}, {1, 0, 1}}) {
            try {
                strategie.deplacerDiagonalement(drone, delta[0], delta[1], delta[2]);
                fail("Un déplacement diagonal doit modifier x, y et z");
            } catch (IllegalArgumentException e) {
                assertEquals("Un déplacement diagonal doit modifier x y et z", e.getMessage());
            }
        }
        assertEquals(new Position3D(5, 5, 2), drone.getPosition());
    }

    @Test(expected = IllegalArgumentException.class)
    public void droneObligatoire() {
        new StrategieDeplacementDrone().deplacerHorizontalement(null, 1, 0);
    }

    private static Drone droneEnVol(int x, int y, int z) {
        return new Drone(new Position3D(x, y, z), PERIMETRE, EDirection.NORTH);
    }
}
