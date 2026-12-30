package modele;

import exceptions.DeplacementException;
import org.junit.Test;
import service.RobotManager;
import strategie.DeplacementAspirateur;

import static enumerations.EDeplacement.A;
import static enumerations.EDeplacement.D;
import static enumerations.EDirection.*;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;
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

    @Test
    public void avanceVersLeNordEtLOuestJusquaLaBordure() throws DeplacementException {
        Aspirateur nord = new Aspirateur(3, 3, 2, 2, NORTH);
        Aspirateur ouest = new Aspirateur(3, 3, 2, 2, WEST);

        new RobotManager(nord).deplacement(A);
        new RobotManager(ouest).deplacement(A);

        assertPosition(nord, 2, 0, NORTH);
        assertPosition(ouest, 0, 2, WEST);
    }

    @Test
    public void resteSurPlaceDevantUnObstacleImmediat() throws DeplacementException {
        Aspirateur aspirateur = new Aspirateur(3, 3, 1, 1, NORTH);
        aspirateur.getGrille().ajouterObstacle(1, 0);

        new RobotManager(aspirateur).deplacement(A);

        assertPosition(aspirateur, 1, 1, NORTH);
    }

    @Test
    public void refuseUneCommandeOuUnRobotAbsent() {
        DeplacementAspirateur strategie = new DeplacementAspirateur();
        Aspirateur aspirateur = new Aspirateur(3, 3, 1, 1, NORTH);

        assertThrows(IllegalArgumentException.class, () -> strategie.deplacer(null, A));
        assertThrows(IllegalArgumentException.class, () -> strategie.deplacer(aspirateur, null));
    }

    private static void assertPosition(Aspirateur robot, int x, int y,
                                       enumerations.EDirection direction) {
        assertEquals(x, robot.getCaseFinale().getX());
        assertEquals(y, robot.getCaseFinale().getY());
        assertEquals(direction, robot.getSens());
    }
}
