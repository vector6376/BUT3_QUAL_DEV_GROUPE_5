import modele.Case;
import modele.Matrice;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;


public class TestMatrice {

    private Matrice matrice;

    @Before
    public void setUp() {
        matrice = new Matrice(4, 7);
    }

    @Test
    // Méthode pour vérifier que la matrice est correctement initialisée
    public void testMatriceEstCorrecte() {
        boolean res = matriceEstCorrecte();
        Assert.assertTrue(res);
    }


    private boolean matriceEstCorrecte() {
        // Vérifie que le nombre de cases est correct
        // et que chaque case a les bonnes coordonnées
        if (matrice.getCases().size() != matrice.getNb_lignes() * matrice.getNb_colonnes()) {
            return false;
        }

        for (int x = 0; x < matrice.getNb_lignes(); x++) {
            for (int y = 0; y < matrice.getNb_colonnes(); y++) {
                boolean caseTrouvee = false;
                for (Case c : matrice.getCases()) {
                    if (c.getX() == x && c.getY() == y) {
                        caseTrouvee = true;
                        break;
                    }
                }
                if (!caseTrouvee) {
                    return false;
                }
            }
        }
       return true;
    }


}
