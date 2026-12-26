package modele;

import enumerations.EDirection;
import exceptions.HorsPerimetreException;
import org.junit.Test;

import static org.junit.Assert.*;

public class TestDrone {
    private static final Perimetre PERIMETRE = new Perimetre(0, 10, 0, 10, 0, 5);

    @Test
    public void contientAccepteLesLimitesEtRefuseUnePositionHorsZone() {
        assertTrue(PERIMETRE.contient(new Position3D(0, 0, 0)));
        assertTrue(PERIMETRE.contient(new Position3D(10, 10, 5)));
        assertFalse(PERIMETRE.contient(new Position3D(-1, 5, 2)));
        assertFalse(PERIMETRE.contient(new Position3D(5, 11, 2)));
        assertFalse(PERIMETRE.contient(new Position3D(5, 5, 6)));
        assertFalse(PERIMETRE.contient(null));
    }

    @Test(expected = HorsPerimetreException.class)
    public void constructeurRefuseUnePositionInitialeHorsPerimetre() {
        new Drone(new Position3D(-1, 2, 0), PERIMETRE, EDirection.NORTH);
    }

    @Test
    public void positionHorsPerimetreEstRefuseeSansDeplacerLeDrone() {
        Drone drone = nouveauDroneAuSol();
        Position3D positionAvant = drone.getPosition();

        try {
            drone.setPosition(new Position3D(11, 3, 0));
            fail("Une position hors périmètre doit être refusée");
        } catch (HorsPerimetreException attendue) {
            assertEquals(positionAvant, drone.getPosition());
        }
    }

    @Test(expected = IllegalArgumentException.class)
    public void perimetreRefuseDesBornesInversees() {
        new Perimetre(5, 0, 0, 10, 0, 5);
    }

    @Test(expected = IllegalArgumentException.class)
    public void perimetreRefuseUneAltitudeMinimaleNegative() {
        new Perimetre(0, 10, 0, 10, -1, 5);
    }

    @Test
    public void decollageFaitMonterLeDroneEtLeMetEnVol() {
        Drone drone = nouveauDroneAuSol();

        drone.decoller();

        assertEquals(new Position3D(2, 3, 1), drone.getPosition());
        assertTrue(drone.isEnVol());
    }

    @Test(expected = IllegalStateException.class)
    public void decollageEstRefuseSiLeDroneEstDejaEnVol() {
        Drone drone = new Drone(new Position3D(2, 3, 1), PERIMETRE, EDirection.NORTH);

        drone.decoller();
    }

    @Test
    public void decollageRefuseSiLePerimetreNePermetPasDeMonterEtGardeLaPosition() {
        Perimetre perimetre = new Perimetre(0, 10, 0, 10, 0, 0);
        Drone drone = new Drone(new Position3D(2, 3, 0), perimetre, EDirection.NORTH);

        try {
            drone.decoller();
            fail("Le décollage hors altitude autorisée doit être refusé");
        } catch (IllegalStateException attendue) {
            assertEquals(new Position3D(2, 3, 0), drone.getPosition());
            assertFalse(drone.isEnVol());
        }
    }

    @Test
    public void atterrissageRameneLeDroneAuSolSansChangerXy() {
        Drone drone = new Drone(new Position3D(2, 3, 4), PERIMETRE, EDirection.NORTH);

        drone.atterrir();

        assertEquals(new Position3D(2, 3, 0), drone.getPosition());
        assertFalse(drone.isEnVol());
    }

    @Test(expected = IllegalStateException.class)
    public void atterrissageEstRefuseSiLeDroneEstDejaAuSol() {
        nouveauDroneAuSol().atterrir();
    }

    @Test
    public void rotationChangeSeulementLOrientation() {
        Drone drone = nouveauDroneAuSol();
        Position3D positionAvant = drone.getPosition();

        drone.tourner();
        assertEquals(EDirection.EAST, drone.getSens());
        drone.tourner();
        assertEquals(EDirection.SOUTH, drone.getSens());
        drone.tourner();
        assertEquals(EDirection.WEST, drone.getSens());
        drone.tourner();
        assertEquals(EDirection.NORTH, drone.getSens());
        assertEquals(positionAvant, drone.getPosition());
    }

    private static Drone nouveauDroneAuSol() {
        return new Drone(new Position3D(2, 3, 0), PERIMETRE, EDirection.NORTH);
    }
}
