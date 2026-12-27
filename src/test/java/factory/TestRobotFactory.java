package factory;

import enumerations.EDirection;
import exceptions.IncompatibiliteRobotException;
import interfaces.IRobot;
import modele.Aspirateur;
import modele.Drone;
import modele.Perimetre;
import modele.Position3D;
import modele.Tondeuse;
import org.junit.Test;

import java.lang.reflect.Constructor;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

public class TestRobotFactory {

    @Test
    public void constructeurEstPrive() throws Exception {
        Constructor<RobotFactory> constructeur = RobotFactory.class.getDeclaredConstructor();
        constructeur.setAccessible(true);

        assertTrue(constructeur.newInstance() instanceof RobotFactory);
    }

    @Test
    public void creeTondeuseEtAccepteEspacesEtMinuscules() {
        IRobot robot = RobotFactory.creerRobot(" tondeuse ", 5, 5, 2, 3, EDirection.NORTH);

        assertTrue(robot instanceof Tondeuse);
        assertEquals(2, robot.getCaseFinale().getX());
        assertEquals(3, robot.getCaseFinale().getY());
    }

    @Test
    public void creeAspirateur() {
        IRobot robot = RobotFactory.creerRobot("ASPIRATEUR", 4, 6, 1, 2, EDirection.EAST);

        assertTrue(robot instanceof Aspirateur);
        assertEquals(EDirection.EAST, robot.getSens());
    }

    @Test
    public void creeDroneAvecSesParametres3D() {
        Perimetre perimetre = new Perimetre(0, 5, 0, 5, 0, 3);
        Position3D depart = new Position3D(1, 2, 0);

        Drone drone = RobotFactory.creerRobot("DRONE", depart, perimetre, EDirection.NORTH);

        assertEquals(depart, drone.getPosition());
        assertEquals(perimetre, drone.getPerimetre());
    }

    @Test
    public void refuseUnTypeInconnuAvecLaListeDesTypesAcceptes() {
        try {
            RobotFactory.creerRobot("ROBOT_INCONNU", 5, 5, 0, 0, EDirection.NORTH);
            fail("Un type inconnu doit être refusé");
        } catch (IllegalArgumentException exception) {
            assertTrue(exception.getMessage().contains("ROBOT_INCONNU"));
            assertTrue(exception.getMessage().contains("TONDEUSE, ASPIRATEUR, DRONE"));
        }
    }

    @Test
    public void refuseUnTypeNullAvecUnMessageExplicite() {
        try {
            RobotFactory.creerRobot(null, 5, 5, 0, 0, EDirection.NORTH);
            fail("Un type null doit être refusé");
        } catch (IllegalArgumentException exception) {
            assertTrue(exception.getMessage().contains("Type de robot inconnu : null"));
        }
    }

    @Test
    public void refuseLesParametres2DPourUnDrone() {
        try {
            RobotFactory.creerRobot("DRONE", 5, 5, 0, 0, EDirection.NORTH);
            fail("Un drone doit recevoir une position 3D et un périmètre");
        } catch (IncompatibiliteRobotException exception) {
            assertTrue(exception.getMessage().contains("position 3D"));
        }
    }

    @Test
    public void refuseLesParametres3DPourUnRobotAuSol() {
        try {
            RobotFactory.creerRobot("TONDEUSE", new Position3D(1, 2, 0),
                    new Perimetre(0, 5, 0, 5, 0, 3), EDirection.NORTH);
            fail("Une tondeuse doit recevoir les dimensions d'une grille 2D");
        } catch (IncompatibiliteRobotException exception) {
            assertTrue(exception.getMessage().contains("grille 2D"));
        }
    }
}
