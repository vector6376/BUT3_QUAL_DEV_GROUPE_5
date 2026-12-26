package service;

import enumerations.EDirection;
import exceptions.DeplacementInvalideException;
import exceptions.ErreurExecutionException;
import modele.Tondeuse;
import org.junit.Test;

import static enumerations.EDeplacement.A;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.fail;

public class TestRobotManager {

    @Test
    public void enveloppeUneErreurDeDeplacementAvecLaCommandeEnCause() throws Exception {
        Tondeuse tondeuse = new Tondeuse(2, 2, 2, 2, EDirection.SOUTH);
        RobotManager manager = new RobotManager(tondeuse);

        try {
            manager.deplacement(A);
            fail("Le déplacement hors grille doit être refusé");
        } catch (ErreurExecutionException exception) {
            assertEquals("Erreur pendant l'exécution de la commande A", exception.getMessage());
            assertSame(DeplacementInvalideException.class, exception.getCause().getClass());
        }
    }

    @Test(expected = IllegalArgumentException.class)
    public void refuseUnRobotNull() {
        new RobotManager(null);
    }
}
