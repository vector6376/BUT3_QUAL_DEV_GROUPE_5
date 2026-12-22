package commande;

import exceptions.DeplacementException;

/**
 * Instruction exécutable sur un robot (rôle « commande » du pattern Command).
 *
 * <p>Une instruction représente une seule opération lue dans un fichier de paramétrage :
 * avancer, tourner, décoller, aller à une position... Elle est créée pendant
 * l'interprétation du fichier, sans robot, puis exécutée plus tard par l'exécuteur
 * d'instructions. L'exécuteur ne connaît que cette interface : ajouter une instruction
 * revient à ajouter une implémentation, sans modifier l'exécuteur.</p>
 *
 * <p>Une implémentation ne doit contenir aucune logique de mouvement : elle délègue
 * à une opération existante du robot ou à sa stratégie de déplacement, qui font
 * respecter les limites du robot (bord de la grille, périmètre, état en vol).</p>
 *
 * <p>Les implémentations doivent redéfinir {@link Object#toString()} pour renvoyer
 * le libellé de l'instruction tel qu'il apparaît dans le fichier (par exemple
 * {@code "A"} ou {@code "MONTER 2"}) : il est repris dans les messages d'erreur.</p>
 *
 * @param <R> type de robot qui peut recevoir l'instruction
 */
@FunctionalInterface
public interface Instruction<R> {

    /**
     * Exécute l'instruction sur le robot donné.
     *
     * @param robot robot qui reçoit l'instruction ; ne doit pas être {@code null}
     * @throws DeplacementException si le robot ne peut pas réaliser l'opération,
     *                              par exemple une sortie de grille ou de périmètre
     */
    void executer(R robot) throws DeplacementException;
}
