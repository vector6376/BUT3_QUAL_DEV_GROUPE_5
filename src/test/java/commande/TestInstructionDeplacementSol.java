package commande;

import enumerations.EDeplacement;
import enumerations.EDirection;
import enumerations.EModeDeplacement;
import exceptions.DeplacementException;
import modele.Tondeuse;
import org.junit.Test;

import static org.junit.Assert.*;

public class TestInstructionDeplacementSol {

    @Test
    public void avancerDeplaceLaTondeuseDUneCaseDansSonSens() throws DeplacementException {
        Tondeuse tondeuse = new Tondeuse(5, 5, 2, 2, EDirection.NORTH);

        new InstructionDeplacementSol(EDeplacement.A).executer(tondeuse);

        assertPosition(tondeuse, 2, 1, EDirection.NORTH);
    }

    @Test
    public void gaucheEtDroiteFontPivoterSansDeplacer() throws DeplacementException {
        Tondeuse tondeuse = new Tondeuse(5, 5, 2, 2, EDirection.NORTH);

        new InstructionDeplacementSol(EDeplacement.G).executer(tondeuse);
        assertPosition(tondeuse, 2, 2, EDirection.WEST);

        new InstructionDeplacementSol(EDeplacement.D).executer(tondeuse);
        new InstructionDeplacementSol(EDeplacement.D).executer(tondeuse);
        assertPosition(tondeuse, 2, 2, EDirection.EAST);
    }

    @Test
    public void avancerUtiliseLaStrategieDuModeRapide() throws DeplacementException {
        Tondeuse tondeuse = new Tondeuse(5, 5, 1, 3, EDirection.EAST, EModeDeplacement.RAPIDE);

        new InstructionDeplacementSol(EDeplacement.A).executer(tondeuse);

        assertPosition(tondeuse, 3, 3, EDirection.EAST);
    }

    @Test
    public void sortieDeGrilleLeveUneExceptionEtLaTondeuseNeBougePas() {
        Tondeuse tondeuse = new Tondeuse(5, 5, 0, 0, EDirection.NORTH);

        try {
            new InstructionDeplacementSol(EDeplacement.A).executer(tondeuse);
            fail("Une sortie de grille doit lever une DeplacementException");
        } catch (DeplacementException e) {
            assertPosition(tondeuse, 0, 0, EDirection.NORTH);
        }
    }

    @Test(expected = IllegalArgumentException.class)
    public void commandeObligatoire() {
        new InstructionDeplacementSol(null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void robotObligatoire() throws DeplacementException {
        new InstructionDeplacementSol(EDeplacement.A).executer(null);
    }

    @Test
    public void accepteUniquementUnRobotAuSol() {
        InstructionDeplacementSol instruction = new InstructionDeplacementSol(EDeplacement.A);

        assertTrue(instruction.accepte(new Tondeuse(5, 5, 1, 1, EDirection.NORTH)));
        assertTrue(instruction.accepte(new modele.Aspirateur(5, 5, 1, 1, EDirection.NORTH)));
        assertFalse(instruction.accepte(new modele.Drone(new modele.Position3D(1, 1, 0),
                new modele.Perimetre(0, 5, 0, 5, 0, 3), EDirection.NORTH)));
        assertFalse(instruction.accepte(null));
    }

    @Test
    public void libelleEtCommande() {
        InstructionDeplacementSol instruction = new InstructionDeplacementSol(EDeplacement.G);

        assertEquals("G", instruction.toString());
        assertEquals(EDeplacement.G, instruction.getCommande());
    }

    private static void assertPosition(Tondeuse tondeuse, int x, int y, EDirection sens) {
        assertEquals(x, tondeuse.getCaseFinale().getX());
        assertEquals(y, tondeuse.getCaseFinale().getY());
        assertEquals(sens, tondeuse.getSens());
    }
}
