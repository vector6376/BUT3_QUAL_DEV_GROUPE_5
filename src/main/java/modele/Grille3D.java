package modele;

import java.util.ArrayList;
import java.util.List;

/** grille composée de couches pour chaque altitude */
public class Grille3D extends Grille2D {

	private final List<Grille2D> couches;

	public Grille3D(int lignes, int colonnes, int profondeur) {
		super(lignes, colonnes);
		this.couches = new ArrayList<>();
		for (int z = 0; z < profondeur; z++) {
			couches.add(new Grille2D(lignes, colonnes));
		}
	}

	@Override
	public int getTaille() {
		int taille = super.getTaille();
		for (Grille2D couche : couches) {
			taille += couche.getTaille();
		}
		return taille;
	}

	public Case getCase(int x, int y, int z) {
		return getCouche(z).getCase(x, y);
	}

	/** ajoute un obstacle à la position indiquée */
	public void ajouterObstacle(int x, int y, int z) {
		getCouche(z).ajouterObstacle(x, y);
	}

	/** indique si la position contient un obstacle */
	public boolean estObstacle(int x, int y, int z) {
		return getCouche(z).estObstacle(x, y);
	}

	private Grille2D getCouche(int z) {
		if (z == 0) {
			return this;
		}
		if (z < 0 || z > couches.size()) {
			throw new IndexOutOfBoundsException("Case hors de la grille : z = " + z);
		}
		return couches.get(z - 1);
	}
}
