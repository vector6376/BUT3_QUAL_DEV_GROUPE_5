package modele;

import java.util.ArrayList;
import java.util.List;

public class Matrice {
    private int nb_lignes;
    private int nb_colonnes;

    private List<Case> cases;

    public Matrice(int nb_lignes, int nb_colonnes) {
        this.nb_lignes = nb_lignes;
        this.nb_colonnes = nb_colonnes;
        this.cases = new ArrayList<>();
        initialiserCases();
    }

    private void initialiserCases() {
        getCases().clear();

        for (int x = 0; x < getNb_lignes(); x++) {
            for (int y = 0; y < getNb_colonnes(); y++) {
                getCases().add(new Case(x, y));
            }
        }
    }

    public List<Case> getCases() {
        return cases;
    }

    public int getNb_lignes() {
        return nb_lignes;
    }

    public int getNb_colonnes() {
        return nb_colonnes;
    }
}
