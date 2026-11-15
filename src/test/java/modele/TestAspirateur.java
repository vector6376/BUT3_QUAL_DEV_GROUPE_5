package modele;

import exceptions.DeplacementException;
import org.junit.Test;
import service.RobotManager;

import static enumerations.EDeplacement.A;
import static enumerations.EDeplacement.D;
import static enumerations.EDirection.*;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class TestAspirateur {

    @Test
    public void avanceJusquaLaCaseAvantUnObstacle() throws DeplacementException {
        Aspirateur aspirateur = new Aspirateur(5, 5, 1, 2, EAST);
        aspirateur.getGrille().ajouterObstacle(4, 2);

        new RobotManager(aspirateur).deplacement(A);

        assertPosition(aspirateur, 3, 2, EAST);
        assertTrue(aspirateur.getGrille().estObstacle(4, 2));
    }

    @Test
    public void avanceJusquaLaLimiteSansSortirDeLaGrille() throws DeplacementException {
        Aspirateur aspirateur = new Aspirateur(2, 3, 1, 1, SOUTH);

        new RobotManager(aspirateur).deplacement(A);

        assertPosition(aspirateur, 1, 3, SOUTH);
    }

    @Test
    public void uneRotationChangeLaDirectionSansChangerLaPosition() throws DeplacementException {
        Aspirateur aspirateur = new Aspirateur(3, 3, 2, 2, NORTH);
        RobotManager manager = new RobotManager(aspirateur);

        manager.deplacement(D);

        assertPosition(aspirateur, 2, 2, EAST);
    }

    private static void assertPosition(Aspirateur robot, int x, int y,
                                       enumerations.EDirection direction) {
        assertEquals(x, robot.getCaseFinale().getX());
        assertEquals(y, robot.getCaseFinale().getY());
        assertEquals(direction, robot.getSens());
    }
}
