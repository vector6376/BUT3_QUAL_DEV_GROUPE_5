package commande;

import exceptions.DeplacementException;

@FunctionalInterface
public interface Instruction<R> {

    void executer(R robot) throws DeplacementException;
}
