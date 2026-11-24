package strategie;

import enumerations.EDeplacement;
import enumerations.EDirection;
import exceptions.DeplacementException;
import modele.Tondeuse;
import org.junit.Before;
import org.junit.Test;

import static enumerations.EDeplacement.*;
import static enumerations.EDirection.*;
import static org.junit.Assert.*;

/** Tests unitaires de la stratégie de la tondeuse, appelée sans passer par RobotManager. */
public class TestStrategieTondeuse {

    private StrategieTondeuse strategie;

    @Before
    public void setUp() {
        strategie = new StrategieTondeuse();
    }

    @Test
    public void avancerVersLeNordDecrementeY() throws DeplacementException {
        assertAvance(NORTH, 2, 1);
    }

    @Test
    public void avancerVersLEstIncrementeX() throws DeplacementException {
        assertAvance(EAST, 3, 2);
    }

    @Test
    public void avancerVersLeSudIncrementeY() throws DeplacementException {
        assertAvance(SOUTH, 2, 3);
    }

    @Test
    public void avancerVersLOuestDecrementeX() throws DeplacementException {
        assertAvance(WEST, 1, 2);
    }

    @Test
    public void quatreRotationsADroiteFontUnTourComplet() throws DeplacementException {
        Tondeuse tondeuse = new Tondeuse(5, 5, 2, 2, NORTH);
        EDirection[] attendues = {EAST, SOUTH, WEST, NORTH};
        for (EDirection attendue : attendues) {
            strategie.deplacer(tondeuse, D);
            assertEquals(attendue, tondeuse.getSens());
        }
        assertPosition(tondeuse, 2, 2);
    }

    @Test
    public void quatreRotationsAGaucheFontUnTourComplet() throws DeplacementException {
        Tondeuse tondeuse = new Tondeuse(5, 5, 2, 2, NORTH);
        EDirection[] attendues = {WEST, SOUTH, EAST, NORTH};
        for (EDirection attendue : attendues) {
            strategie.deplacer(tondeuse, G);
            assertEquals(attendue, tondeuse.getSens());
        }
        assertPosition(tondeuse, 2, 2);
    }

    @Test
    public void sortieParLeBordMaxLeveUneExceptionEtConserveLaPosition() {
        Tondeuse tondeuse = new Tondeuse(5, 5, 5, 5, SOUTH);
        try {
            strategie.deplacer(tondeuse, A);
            fail("Une DeplacementException était attendue");
        } catch (DeplacementException attendue) {
            assertPosition(tondeuse, 5, 5);
            assertEquals(SOUTH, tondeuse.getSens());
        }
    }

    @Test
    public void laStrategieRapideAvanceDeDeuxCasesAvecLaMemeLogique() throws DeplacementException {
        Tondeuse tondeuse = new Tondeuse(5, 5, 2, 2, SOUTH);
        new DeplacementRapide().deplacer(tondeuse, A);
        assertPosition(tondeuse, 2, 4);
    }

    @Test(expected = IllegalArgumentException.class)
    public void robotNullInterdit() throws DeplacementException {
        strategie.deplacer(null, A);
    }

    @Test(expected = IllegalArgumentException.class)
    public void commandeNullInterdite() throws DeplacementException {
        strategie.deplacer(new Tondeuse(5, 5, 1, 1, NORTH), null);
    }

    private void assertAvance(EDirection sens, int xAttendu, int yAttendu) throws DeplacementException {
        Tondeuse tondeuse = new Tondeuse(5, 5, 2, 2, sens);
        strategie.deplacer(tondeuse, EDeplacement.A);
        assertPosition(tondeuse, xAttendu, yAttendu);
        assertEquals(sens, tondeuse.getSens());
    }

    private static void assertPosition(Tondeuse tondeuse, int x, int y) {
        assertEquals(x, tondeuse.getCaseFinale().getX());
        assertEquals(y, tondeuse.getCaseFinale().getY());
    }
}
