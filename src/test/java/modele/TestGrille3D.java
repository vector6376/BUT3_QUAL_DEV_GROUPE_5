package modele;

import exceptions.CoordonneesInvalidesException;
import org.junit.Test;

import static org.junit.Assert.*;

public class TestGrille3D {

    @Test
    public void compteLeSolEtLesCouchesEnAltitude() {
        Grille3D grille = new Grille3D(1, 2, 2);

        assertEquals(18, grille.getTaille());
        assertEquals(1, grille.getCase(1, 2, 2).getX());
        assertEquals(2, grille.getCase(1, 2, 2).getY());
    }

    @Test
    public void unObstacleResteDansSaCouche() {
        Grille3D grille = new Grille3D(2, 2, 2);

        grille.ajouterObstacle(1, 1, 1);

        assertTrue(grille.estObstacle(1, 1, 1));
        assertFalse(grille.estObstacle(1, 1, 0));
        assertFalse(grille.estObstacle(1, 1, 2));
    }

    @Test
    public void refuseLesCoordonneesHorsGrille() {
        Grille3D grille = new Grille3D(2, 2, 2);

        assertThrows(IndexOutOfBoundsException.class, () -> grille.getCase(0, 0, -1));
        assertThrows(IndexOutOfBoundsException.class, () -> grille.getCase(0, 0, 3));
        assertThrows(CoordonneesInvalidesException.class, () -> grille.getCase(3, 0, 1));
    }
}
