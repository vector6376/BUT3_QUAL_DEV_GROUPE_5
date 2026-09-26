package modele;

public class Matrice {
    this.nb_lignes;
    this.nb_colonnes = nb_colonnes;
    this.cases = new ArrayList<>();
    initialiserCases();
}

private void initialiserCases() {
    cases.clear();

    for (int x = 0; x < nb_lignes; x++) {
        cases.add(new Cases(x, y));
    }
}