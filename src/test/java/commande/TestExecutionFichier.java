package commande;

import dao.LecteurFichier;
import enumerations.EDirection;
import factory.RobotFactory;
import interfaces.IRobot;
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
        assertTrue(robot instanceof Tondeuse);
        assertEquals(x, robot.getCaseFinale().getX());
        assertEquals(y, robot.getCaseFinale().getY());
        assertEquals(sens, robot.getSens());
    }
}
