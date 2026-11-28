package strategie;

/** avance de deux cases avec la commande a */
public class DeplacementRapide extends StrategieTondeuse {
    @Override
    protected int nombreCasesParAvance() {
        return 2;
    }
}
