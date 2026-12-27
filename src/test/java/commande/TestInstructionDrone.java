package commande;

import enumerations.EDirection;
import exceptions.DeplacementException;
import exceptions.DeplacementInvalideException;
import exceptions.HorsPerimetreException;
import modele.Drone;
import modele.Perimetre;
import modele.Position3D;
import org.junit.Test;

import static org.junit.Assert.*;

public class TestInstructionDrone {

    private static final Perimetre PERIMETRE = new Perimetre(0, 5, 0, 5, 0, 3);

    @Test
    public void decollerEtAtterrir() throws DeplacementException {
        Drone drone = nouveauDroneAuSol();

        InstructionDrone.decoller().executer(drone);
        assertEquals(new Position3D(1, 1, 1), drone.getPosition());
        assertTrue(drone.isEnVol());

        InstructionDrone.atterrir().executer(drone);
        assertEquals(new Position3D(1, 1, 0), drone.getPosition());
        assertFalse(drone.isEnVol());
    }

    @Test
    public void monterEtDescendre() throws DeplacementException {
        Drone drone = nouveauDroneEnVol();

        InstructionDrone.monter(2).executer(drone);
        assertEquals(new Position3D(1, 1, 3), drone.getPosition());

        InstructionDrone.descendre(1).executer(drone);
        assertEquals(new Position3D(1, 1, 2), drone.getPosition());
    }

    @Test
    public void tournerChangeLeSensSansDeplacer() throws DeplacementException {
        Drone drone = nouveauDroneAuSol();

        InstructionDrone.tourner().executer(drone);

        assertEquals(EDirection.EAST, drone.getSens());
        assertEquals(new Position3D(1, 1, 0), drone.getPosition());
    }

    @Test
    public void volStationnaireGardeLaPosition() throws DeplacementException {
        Drone drone = nouveauDroneEnVol();

        InstructionDrone.volStationnaire().executer(drone);

        assertEquals(new Position3D(1, 1, 1), drone.getPosition());
    }

    @Test
    public void deplacementsHorizontalEtDiagonal() throws DeplacementException {
        Drone drone = nouveauDroneEnVol();

        InstructionDrone.deplacerHorizontalement(2, 1).executer(drone);
        assertEquals(new Position3D(3, 2, 1), drone.getPosition());

        InstructionDrone.deplacerDiagonalement(1, 1, 1).executer(drone);
        assertEquals(new Position3D(4, 3, 2), drone.getPosition());
    }

    @Test
    public void allerAPuisRetourAuPointDeDepart() throws DeplacementException {
        Drone drone = nouveauDroneEnVol();

        InstructionDrone.allerA(3, 3, 2).executer(drone);
        assertEquals(new Position3D(3, 3, 2), drone.getPosition());

        InstructionDrone.retourPointDeDepart().executer(drone);
        assertEquals(new Position3D(1, 1, 0), drone.getPosition());
        assertFalse(drone.isEnVol());
    }

    @Test
    public void atterrirAuSolEstRefuse() {
        Drone drone = nouveauDroneAuSol();

        try {
            InstructionDrone.atterrir().executer(drone);
            fail("Atterrir au sol doit lever une DeplacementException");
        } catch (DeplacementException e) {
            assertEquals("Le drone est déjà au sol", e.getMessage());
            assertTrue(e.getCause() instanceof IllegalStateException);
        }
    }

    @Test
    public void cibleHorsPerimetreEstRefusee() {
        Drone drone = nouveauDroneEnVol();

        try {
            InstructionDrone.allerA(9, 9, 1).executer(drone);
            fail("Une cible hors périmètre doit lever une DeplacementException");
        } catch (DeplacementException e) {
            assertTrue(e instanceof DeplacementInvalideException);
            assertEquals(new Position3D(1, 1, 1), drone.getPosition());
        }
    }

    @Test
    public void deplacementHorizontalHorsPerimetreEstRefuse() {
        Drone drone = nouveauDroneEnVol();

        try {
            InstructionDrone.deplacerHorizontalement(10, 0).executer(drone);
            fail("Un déplacement hors périmètre doit lever une DeplacementException");
        } catch (DeplacementException e) {
            assertTrue(e.getCause() instanceof IllegalArgumentException);
            assertEquals(new Position3D(1, 1, 1), drone.getPosition());
        }
    }

    @Test
    public void monterAuDelaDuPlafondEstRefuse() {
        Drone drone = nouveauDroneEnVol();

        try {
            InstructionDrone.monter(5).executer(drone);
            fail("Monter au-delà du plafond doit lever une DeplacementException");
        } catch (DeplacementException e) {
            assertTrue(e.getCause() instanceof HorsPerimetreException);
            assertEquals("Le drone ne peut pas monter de 5 : le périmètre autorisé serait dépassé", e.getMessage());
            assertEquals(new Position3D(1, 1, 1), drone.getPosition());
        }
    }

    @Test
    public void monterJusquAuPlafondEstAccepte() throws DeplacementException {
        Drone drone = nouveauDroneEnVol();

        InstructionDrone.monter(2).executer(drone);

        assertEquals(3, drone.getPosition().getZ());
    }

    @Test
    public void descendreSousLeSolEstRefuse() {
        Drone drone = nouveauDroneEnVol();

        try {
            InstructionDrone.descendre(2).executer(drone);
            fail("Descendre sous le sol doit lever une DeplacementException");
        } catch (DeplacementException e) {
            assertTrue(e.getCause() instanceof HorsPerimetreException);
            assertEquals(new Position3D(1, 1, 1), drone.getPosition());
        }
    }

    @Test
    public void descendreJusquAuSolPoseLeDrone() throws DeplacementException {
        Drone drone = nouveauDroneEnVol();

        InstructionDrone.descendre(1).executer(drone);

        assertEquals(0, drone.getPosition().getZ());
        assertFalse(drone.isEnVol());
    }

    @Test
    public void monterAuSolEstRefuse() {
        try {
            InstructionDrone.monter(1).executer(nouveauDroneAuSol());
            fail("Monter au sol doit lever une DeplacementException");
        } catch (DeplacementException e) {
            assertEquals("Le drone doit être en vol pour monter", e.getMessage());
        }
    }

    @Test
    public void distanceNulleOuNegativeEstRefusee() {
        Drone drone = nouveauDroneEnVol();

        for (InstructionDrone instruction : new InstructionDrone[] {
                InstructionDrone.monter(0), InstructionDrone.descendre(-1) }) {
            try {
                instruction.executer(drone);
                fail(instruction + " doit être refusée");
            } catch (DeplacementException e) {
                assertTrue(e.getCause() instanceof IllegalArgumentException);
            }
        }
        assertEquals(new Position3D(1, 1, 1), drone.getPosition());
    }

    @Test
    public void accepteUniquementUnDrone() {
        assertTrue(InstructionDrone.decoller().accepte(nouveauDroneAuSol()));
        assertFalse(InstructionDrone.decoller().accepte(new modele.Tondeuse(5, 5, 1, 1, EDirection.NORTH)));
        assertFalse(InstructionDrone.decoller().accepte(null));
    }

    @Test(expected = DeplacementException.class)
    public void volStationnaireAuSolEstRefuse() throws DeplacementException {
        InstructionDrone.volStationnaire().executer(nouveauDroneAuSol());
    }

    @Test(expected = IllegalArgumentException.class)
    public void droneObligatoire() throws DeplacementException {
        InstructionDrone.decoller().executer(null);
    }

    @Test
    public void libelles() {
        assertEquals("DECOLLER", InstructionDrone.decoller().toString());
        assertEquals("ATTERRIR", InstructionDrone.atterrir().toString());
        assertEquals("MONTER 2", InstructionDrone.monter(2).toString());
        assertEquals("DESCENDRE 1", InstructionDrone.descendre(1).toString());
        assertEquals("TOURNER", InstructionDrone.tourner().toString());
        assertEquals("STATIONNAIRE", InstructionDrone.volStationnaire().toString());
        assertEquals("HORIZONTAL 2 -1", InstructionDrone.deplacerHorizontalement(2, -1).toString());
        assertEquals("DIAGONAL 1 1 1", InstructionDrone.deplacerDiagonalement(1, 1, 1).toString());
        assertEquals("ALLER 3 3 2", InstructionDrone.allerA(3, 3, 2).toString());
        assertEquals("RETOUR", InstructionDrone.retourPointDeDepart().toString());
    }

    private static Drone nouveauDroneAuSol() {
        return new Drone(new Position3D(1, 1, 0), PERIMETRE, EDirection.NORTH);
    }

    private static Drone nouveauDroneEnVol() {
        Drone drone = nouveauDroneAuSol();
        drone.decoller();
        return drone;
    }
}
