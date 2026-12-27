package commande;

import exceptions.DeplacementException;

@FunctionalInterface
public interface Instruction<R> {

    void executer(R robot) throws DeplacementException;

    // Indique si l'instruction peut être exécutée sur ce robot //
    default boolean accepte(Object robot) {
        return robot != null;
    }
}
