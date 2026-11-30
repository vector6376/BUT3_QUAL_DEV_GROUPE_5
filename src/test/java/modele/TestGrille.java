package modele;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;

public class TestGrille {

    private Grille2D grille;

    @Before
    public void setUp() {
        // Les coordonnées vont de 0 à 5, soit 36 cases
        this.grille = new Grille2D(5,5);
    }

    @Test
    public void testVerifierNombreCases() {
        System.out.println("testVerifierNombreCases");
        Assert.assertEquals(36, grille.getTaille());
    }

}
