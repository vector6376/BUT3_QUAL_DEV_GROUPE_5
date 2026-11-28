package service;

import enumerations.EDirection;
import exceptions.DeplacementInvalideException;
import modele.Drone;
import modele.Perimetre;
import modele.Position3D;
import org.junit.Before;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;

public class TestPilotageDroneService {

    private Perimetre perimetre;
    private Drone drone;
    private PilotageDroneService pilote;

    @Before
    public void setUp() {
        perimetre = new Perimetre(0, 10, 0, 10, 0, 20);
        drone = new Drone(new Position3D(0, 0, 0), perimetre, EDirection.NORTH);
        pilote = new PilotageDroneService(drone);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testConstructeurDroneNullInterdit() {
        new PilotageDroneService(null);
    }

    @Test
    public void testAllerACibleValide() throws DeplacementInvalideException {
        drone.decoller();
        pilote.allerA(3, 5, 4);

        assertEquals(new Position3D(3, 5, 4), drone.getPosition());
        assertTrue(drone.isEnVol());
    }

    @Test
    public void testAllerACibleAuSolEffectueLesDeplacementsHorizontauxAvantLaDescente()
            throws DeplacementInvalideException {
        drone.decoller();

        pilote.allerA(3, 2, 0);

        assertEquals(new Position3D(3, 2, 0), drone.getPosition());
        assertFalse(drone.isEnVol());
    }

    @Test
    public void testCalculerTrajetEtapes() {
        Position3D depart = new Position3D(0, 0, 1);
        Position3D cible = new Position3D(2, 3, 2);

        List<Position3D> etapes = pilote.calculerTrajet(depart, cible);

        assertFalse(etapes.isEmpty());
        assertEquals(new Position3D(0, 0, 2), etapes.get(0));
        assertEquals(new Position3D(1, 1, 2), etapes.get(1));
        assertEquals(new Position3D(2, 2, 2), etapes.get(2));
        assertEquals(new Position3D(2, 3, 2), etapes.get(3));
    }

    @Test
    public void testAllerACibleHorsPerimetreNeBougePas() {
        drone.decoller();
        Position3D positionAvant = drone.getPosition();

        try {
            pilote.allerA(15, 5, 5);
            fail("Une DeplacementInvalideException était attendue");
        } catch (DeplacementInvalideException e) {
            assertEquals(positionAvant, drone.getPosition());
        }
    }

    @Test
    public void testAllerACibleAltitudeNegativeInterdite() {
        drone.decoller();
        Position3D positionAvant = drone.getPosition();

        try {
            pilote.allerA(2, 2, -1);
            fail("Une DeplacementInvalideException était attendue");
        } catch (DeplacementInvalideException e) {
            assertEquals(positionAvant, drone.getPosition());
        }
    }

    @Test(expected = DeplacementInvalideException.class)
    public void testAllerADroneAuSolInterdit() throws DeplacementInvalideException {
        pilote.allerA(2, 2, 2);
    }

    @Test
    public void testRetourPointDeDepartEtAtterrissage() throws DeplacementInvalideException {
        Position3D depart = new Position3D(2, 3, 0);
        Drone droneBase = new Drone(depart, perimetre, EDirection.EAST);
        PilotageDroneService piloteBase = new PilotageDroneService(droneBase);

        droneBase.decoller();
        piloteBase.allerA(7, 8, 6);
        assertEquals(new Position3D(7, 8, 6), droneBase.getPosition());

        piloteBase.retourPointDeDepart();

        assertEquals(new Position3D(2, 3, 0), droneBase.getPosition());
        assertFalse(droneBase.isEnVol());
    }

    @Test(expected = DeplacementInvalideException.class)
    public void testRetourPointDeDepartDejaAuSolInterdit() throws DeplacementInvalideException {
        pilote.retourPointDeDepart();
    }
}
