package modele;

import exceptions.CoordonneesInvalidesException;
import java.util.ArrayList;
import java.util.List;

public class Grille2D {

	private List<Case> cases;
	
	public int getTaille( ) {
		return cases.size();
	}

	/** Renvoie la case aux coordonnées demandées */
	public Case getCase(int x, int y) {
		int maxX = cases.get(cases.size() - 1).getX();
        int maxY = cases.get(cases.size() - 1).getY();
        if (x < 0 || y < 0 || x > maxX || y > maxY) {
            throw new CoordonneesInvalidesException(
                    "Case hors de la grille : (" + x + ", " + y + ")");
        }
        return this.cases.get(x * (maxY + 1) + y);
	}

	/** Marque la case comme obstacle */
	public void ajouterObstacle(int x, int y) {
		getCase(x, y).setObstacle(true);
	}

	/** Indique si la case contient un obstacle */
	public boolean estObstacle(int x, int y) {
		return getCase(x, y).isObstacle();
	}

	public Grille2D(int lignes, int colonnes) {
		initGrille(lignes, colonnes);
	}

	private void initGrille(int lignes, int colonnes) {
		cases = new ArrayList<>();
		for (int x = 0; x <= lignes; x++) {
			for (int y = 0; y <= colonnes; y++) {
				Case element = new Case(x, y);
				cases.add(element);
			}
		}
	}
}
