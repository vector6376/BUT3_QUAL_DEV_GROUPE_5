package strategie;

/** Une commande A fait progresser de deux cases ; rotations identiques. */
public class DeplacementRapide extends StrategieTondeuse {
    @Override
    protected int nombreCasesParAvance() {
        return 2;
    }
}
