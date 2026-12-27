package commande;

import enumerations.EDeplacement;
import enumerations.EDirection;
import exceptions.DeplacementException;
import interfaces.IRobot;
import modele.Aspirateur;
import modele.Drone;
import modele.Perimetre;
import modele.Position3D;
import modele.Tondeuse;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

public class TestExecuteurInstructions {

    @Test
    public void premiereTondeuseDuFichierTondeuseTxt() throws DeplacementException {
        Tondeuse tondeuse = new Tondeuse(5, 5, 1, 2, EDirection.NORTH);

        new ExecuteurInstructions<>(tondeuse).executer(instructionsSol("GAGAGAGAA"));

        assertPosition(tondeuse, 1, 1, EDirection.NORTH);
    }

    @Test
    public void deuxiemeTondeuseDuFichierTondeuseTxt() throws DeplacementException {
        Tondeuse tondeuse = new Tondeuse(5, 5, 3, 3, EDirection.EAST);

        new ExecuteurInstructions<>(tondeuse).executer(instructionsSol("AADAADADDA"));

        assertPosition(tondeuse, 5, 5, EDirection.EAST);
    }

    @Test
    public void aspirateurAvanceJusquAuBord() throws DeplacementException {
        Aspirateur aspirateur = new Aspirateur(5, 5, 1, 1, EDirection.EAST);

        new ExecuteurInstructions<>(aspirateur).executer(instructionsSol("A"));

        assertEquals(5, aspirateur.getCaseFinale().getX());
        assertEquals(1, aspirateur.getCaseFinale().getY());
    }

    @Test
    public void programmeCompletDuDrone() throws DeplacementException {
        Drone drone = new Drone(new Position3D(1, 1, 0), new Perimetre(0, 5, 0, 5, 0, 3), EDirection.NORTH);
        List<InstructionDrone> programme = Arrays.asList(
                InstructionDrone.decoller(),
                InstructionDrone.monter(1),
                InstructionDrone.allerA(3, 3, 2),
                InstructionDrone.volStationnaire(),
                InstructionDrone.tourner(),
                InstructionDrone.retourPointDeDepart());

        new ExecuteurInstructions<>(drone).executer(programme);

        assertEquals(new Position3D(1, 1, 0), drone.getPosition());
        assertEquals(EDirection.EAST, drone.getSens());
        assertFalse(drone.isEnVol());
    }

    @Test
    public void sArreteALaPremiereInstructionRefusee() {
        Tondeuse tondeuse = new Tondeuse(5, 5, 0, 1, EDirection.NORTH);
        List<Instruction<IRobot>> programme = instructionsSol("AADA");

        try {
            new ExecuteurInstructions<>(tondeuse).executer(programme);
            fail("La deuxième instruction sort de la grille et doit lever une DeplacementException");
        } catch (DeplacementException e) {
            assertPosition(tondeuse, 0, 0, EDirection.NORTH);
        }
    }

    @Test
    public void listeVideNeFaitRien() throws DeplacementException {
        Tondeuse tondeuse = new Tondeuse(5, 5, 2, 2, EDirection.NORTH);

        new ExecuteurInstructions<>(tondeuse).executer(Collections.<Instruction<IRobot>>emptyList());

        assertPosition(tondeuse, 2, 2, EDirection.NORTH);
    }

    @Test
    public void executeLesInstructionsDansLOrdre() throws DeplacementException {
        Tondeuse tondeuse = new Tondeuse(5, 5, 2, 2, EDirection.NORTH);
        List<String> ordre = new ArrayList<>();
        List<Instruction<IRobot>> programme = Arrays.asList(
                robot -> ordre.add("premiere"),
                robot -> ordre.add("deuxieme"));

        new ExecuteurInstructions<>(tondeuse).executer(programme);

        assertEquals(Arrays.asList("premiere", "deuxieme"), ordre);
    }

    @Test
    public void getRobotRenvoieLeRobotPilote() {
        Tondeuse tondeuse = new Tondeuse(5, 5, 2, 2, EDirection.NORTH);

        assertSame(tondeuse, new ExecuteurInstructions<>(tondeuse).getRobot());
    }

    @Test(expected = IllegalArgumentException.class)
    public void robotObligatoire() {
        new ExecuteurInstructions<Tondeuse>(null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void listeObligatoire() throws DeplacementException {
        new ExecuteurInstructions<>(new Tondeuse(5, 5, 2, 2, EDirection.NORTH)).executer(null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void instructionAbsenteRefusee() throws DeplacementException {
        Tondeuse tondeuse = new Tondeuse(5, 5, 2, 2, EDirection.NORTH);

        new ExecuteurInstructions<>(tondeuse).executer(Arrays.<Instruction<IRobot>>asList(
                new InstructionDeplacementSol(EDeplacement.A), null));
    }

    private static List<Instruction<IRobot>> instructionsSol(String lettres) {
        List<Instruction<IRobot>> instructions = new ArrayList<>();
        for (char lettre : lettres.toCharArray()) {
            instructions.add(new InstructionDeplacementSol(EDeplacement.valueOf(String.valueOf(lettre))));
        }
        return instructions;
    }

    private static void assertPosition(Tondeuse tondeuse, int x, int y, EDirection sens) {
        assertEquals(x, tondeuse.getCaseFinale().getX());
        assertEquals(y, tondeuse.getCaseFinale().getY());
        assertEquals(sens, tondeuse.getSens());
    }
}
