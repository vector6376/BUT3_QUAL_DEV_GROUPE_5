import modele.Matrice;

public class Main {
    public static void main(String[] args) {
        //System.out.println("Hello world!");
        // TEST Basique
        Matrice matrice = new Matrice(4, 7);
        // Comment tester que la matrice a bien été initialisée avec les bonnes dimensions
        // et que les cases ont été créées correctement ?
        if (matrice.verifierMatrice()) {
            System.out.println("La matrice a été initialisée correctement.");
        } else {
            System.out.println("Erreur dans l'initialisation de la matrice.");
        }
    }
}