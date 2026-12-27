package strategie;

import enumerations.EDeplacement;
import enumerations.EDirection;
import enumerations.EModeDeplacement;
import exceptions.DeplacementException;
import exceptions.DeplacementInvalideException;
import interfaces.IRobot;
import modele.Case;
import modele.Grille2D;
import modele.Tondeuse;
import org.junit.Before;
import org.junit.Test;

import static enumerations.EDeplacement.*;
import static enumerations.EDirection.*;
import static org.junit.Assert.*;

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

    @Test
    public void sortieParChaqueBordEstRefuseeSansBouger() {
        assertSortieRefusee(2, 0, NORTH);
        assertSortieRefusee(5, 2, EAST);
        assertSortieRefusee(2, 5, SOUTH);
        assertSortieRefusee(0, 2, WEST);
    }

    private void assertSortieRefusee(int x, int y, EDirection sens) {
        Tondeuse tondeuse = new Tondeuse(5, 5, x, y, sens);
        try {
            strategie.deplacer(tondeuse, A);
            fail("La tondeuse en (" + x + ", " + y + ") vers " + sens + " doit être refusée");
        } catch (DeplacementException e) {
            assertTrue(e instanceof DeplacementInvalideException);
            assertPosition(tondeuse, x, y);
        }
    }

    @Test
    public void laStrategieRapideRefuseDAvancerAUneCaseDuBord() {
        Tondeuse tondeuse = new Tondeuse(5, 5, 4, 2, EAST, EModeDeplacement.RAPIDE);

        try {
            tondeuse.getStrategieDeplacement().deplacer(tondeuse, A);
            fail("Deux cases vers l'est depuis x = 4 sortent de la grille");
        } catch (DeplacementException e) {
            assertPosition(tondeuse, 4, 2);
        }
    }

    @Test
    public void laStrategieRapideArriveExactementSurLeBord() throws DeplacementException {
        Tondeuse tondeuse = new Tondeuse(5, 5, 3, 2, EAST, EModeDeplacement.RAPIDE);

        tondeuse.getStrategieDeplacement().deplacer(tondeuse, A);

        assertPosition(tondeuse, 5, 2);
    }

    @Test
    public void tournerSansOrientationEstRefuse() throws DeplacementException {
        for (EDeplacement rotation : new EDeplacement[] {G, D}) {
            try {
                strategie.deplacer(new RobotSansOrientation(new Grille2D(5, 5)), rotation);
                fail("Une rotation sans orientation doit être refusée");
            } catch (IllegalArgumentException e) {
                assertEquals("Orientation du robot invalide", e.getMessage());
            }
        }
    }

    @Test
    public void avancerSansOrientationEstRefuse() throws DeplacementException {
        try {
            strategie.deplacer(new RobotSansOrientation(new Grille2D(5, 5)), A);
            fail("Avancer sans orientation doit être refusé");
        } catch (IllegalArgumentException e) {
            assertEquals("Orientation du robot absente", e.getMessage());
        }
    }

    @Test
    public void grilleQuiSortDesIndicesDonneUnDeplacementInvalide() {
        Grille2D grilleDefaillante = new Grille2D(5, 5) {
            @Override
            public Case getCase(int x, int y) {
                throw new IndexOutOfBoundsException("indice " + x);
            }
        };
        RobotSansOrientation robot = new RobotSansOrientation(grilleDefaillante);
        robot.setSens(EAST);

        try {
            strategie.deplacer(robot, A);
            fail("Une case introuvable doit lever une DeplacementInvalideException");
        } catch (DeplacementException e) {
            assertTrue(e instanceof DeplacementInvalideException);
            assertTrue(e.getCause() instanceof IndexOutOfBoundsException);
        }
    }

    // Robot minimal qui peut ne pas avoir d'orientation, ce que Tondeuse interdit //
    private final class RobotSansOrientation implements IRobot {
        private final Grille2D grille;
        private Case caseFinale = new Case(2, 2);
        private EDirection sens;

        RobotSansOrientation(Grille2D grille) {
            this.grille = grille;
        }

        @Override public EDirection getSens() { return sens; }
        @Override public void setSens(EDirection sens) { this.sens = sens; }
        @Override public Case getCaseFinale() { return caseFinale; }
        @Override public void setCaseFinale(Case caseFinale) { this.caseFinale = caseFinale; }
        @Override public Grille2D getGrille() { return grille; }
        @Override public StrategieDeplacement getStrategieDeplacement() { return strategie; }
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
