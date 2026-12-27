package commande;

import dao.LecteurFichier;
import enumerations.EDirection;
import enumerations.EModeDeplacement;
import exceptions.ErreurExecutionException;
import factory.RobotFactory;
import interfaces.IRobot;
import modele.Aspirateur;
import modele.Drone;
import modele.Position3D;
import modele.Tondeuse;
import org.junit.Test;
import parseur.InterpreteurFichier;
import parseur.ProgrammeRobot;

import java.util.List;

import static org.junit.Assert.*;

// Chaîne complète : lecture, interprétation, création puis exécution //
public class TestExecutionFichier {

    private static final String DOSSIER = "src/main/resources/";

    @Test
    public void tondeuseTxtDonneLesPositionsAttendues() throws Exception {
        List<ProgrammeRobot> programmes = interpreter("tondeuse.txt");

        assertEquals(2, programmes.size());
        assertPosition(executerAuSol(programmes.get(0)), 1, 1, EDirection.NORTH);
        assertPosition(executerAuSol(programmes.get(1)), 5, 5, EDirection.EAST);
    }

    @Test
    public void missionDroneRevientAuPointDeDepart() throws Exception {
        ProgrammeRobot programme = interpreter("demos/drone_mission.txt").get(0);
        Drone drone = RobotFactory.creerRobot(programme.getType(), programme.getPositionInitiale(),
                programme.getPerimetre(), programme.getOrientation());

        new ExecuteurInstructions<>(drone).executer(programme.getInstructions());

        assertEquals(new Position3D(1, 1, 0), drone.getPosition());
        assertEquals(EDirection.EAST, drone.getSens());
        assertFalse(drone.isEnVol());
    }

    @Test
    public void demoAspirateurAvanceJusquAuxBords() throws Exception {
        IRobot aspirateur = executerAuSol(interpreter("demos/aspirateur_demo.txt").get(0));

        assertTrue(aspirateur instanceof Aspirateur);
        assertEquals(5, aspirateur.getCaseFinale().getX());
        assertEquals(5, aspirateur.getCaseFinale().getY());
        assertEquals(EDirection.SOUTH, aspirateur.getSens());
    }

    @Test
    public void demoTondeuseRapideSortDeLaGrilleALaDeuxiemeInstruction() throws Exception {
        List<ProgrammeRobot> programmes = interpreter("demos/tondeuse_standard_rapide.txt");
        assertPosition(executerAuSol(programmes.get(0)), 1, 1, EDirection.NORTH);

        ProgrammeRobot rapide = programmes.get(1);
        assertEquals(EModeDeplacement.RAPIDE, rapide.getMode());
        Tondeuse tondeuse = new Tondeuse(rapide.getMaxX(), rapide.getMaxY(), rapide.getPositionInitiale().getX(),
                rapide.getPositionInitiale().getY(), rapide.getOrientation(), rapide.getMode());
        try {
            new ExecuteurInstructions<>(tondeuse).executer(rapide.getInstructions());
            fail("En mode rapide, AADAADADDA sort de la grille");
        } catch (ErreurExecutionException e) {
            assertEquals(2, e.getNumeroInstruction());
            assertPosition(tondeuse, 5, 3, EDirection.EAST);
        }
    }

    private static List<ProgrammeRobot> interpreter(String fichier) throws Exception {
        List<String> lignes = new LecteurFichier().lireLignes(DOSSIER + fichier);
        return new InterpreteurFichier().interpreter(lignes);
    }

    private static IRobot executerAuSol(ProgrammeRobot programme) throws Exception {
        IRobot robot = RobotFactory.creerRobot(programme.getType(), programme.getMaxX(), programme.getMaxY(),
                programme.getPositionInitiale().getX(), programme.getPositionInitiale().getY(),
                programme.getOrientation());
        new ExecuteurInstructions<>(robot).executer(programme.getInstructions());
        return robot;
    }

    private static void assertPosition(IRobot robot, int x, int y, EDirection sens) {
        assertEquals(x, robot.getCaseFinale().getX());
        assertEquals(y, robot.getCaseFinale().getY());
        assertEquals(sens, robot.getSens());
    }
}
