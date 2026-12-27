package exceptions;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;

public class TestExceptions {

    @Test
    public void deplacementExceptionConserveMessageEtCause() {
        Throwable cause = new IllegalStateException("cause");
        DeplacementException exception = new DeplacementException("déplacement", cause);

        assertEquals("déplacement", exception.getMessage());
        assertSame(cause, exception.getCause());
    }

    @Test
    public void deplacementExceptionPeutEtreCreeSansCause() {
        assertEquals("déplacement", new DeplacementException("déplacement").getMessage());
    }

    @Test
    public void deplacementInvalideConserveMessageEtCause() {
        Throwable cause = new IllegalArgumentException("cause");
        DeplacementInvalideException exception = new DeplacementInvalideException("invalide", cause);

        assertEquals("invalide", exception.getMessage());
        assertSame(cause, exception.getCause());
    }

    @Test
    public void deplacementInvalidePeutEtreCreeSansCause() {
        assertEquals("invalide", new DeplacementInvalideException("invalide").getMessage());
    }

    @Test
    public void coordonneesInvalidesConserveMessageEtCause() {
        Throwable cause = new ArithmeticException("cause");
        CoordonneesInvalidesException exception = new CoordonneesInvalidesException("coordonnées", cause);

        assertEquals("coordonnées", exception.getMessage());
        assertSame(cause, exception.getCause());
    }

    @Test
    public void coordonneesInvalidesPeutEtreCreeSansCause() {
        assertEquals("coordonnées", new CoordonneesInvalidesException("coordonnées").getMessage());
    }

    @Test
    public void erreurExecutionConserveContexteEtCause() {
        Throwable cause = new DeplacementInvalideException("mouvement impossible");
        ErreurExecutionException exception = new ErreurExecutionException(3, "A", cause);

        assertEquals(3, exception.getNumeroInstruction());
        assertEquals("A", exception.getInstruction());
        assertSame(cause, exception.getCause());
    }

    @Test
    public void erreurExecutionSansNumeroIndiqueQueLeContexteEstInconnu() {
        Throwable cause = new DeplacementException("mouvement impossible");
        ErreurExecutionException exception = new ErreurExecutionException("échec", cause);

        assertEquals(-1, exception.getNumeroInstruction());
        assertNull(exception.getInstruction());
        assertSame(cause, exception.getCause());
    }

    @Test
    public void exceptionsPerimetreEtIncompatibiliteConserventLeMessage() {
        HorsPerimetreException horsPerimetre = new HorsPerimetreException("hors périmètre");
        Throwable cause = new IllegalStateException("cause");
        HorsPerimetreException horsPerimetreAvecCause = new HorsPerimetreException("hors périmètre", cause);
        IncompatibiliteRobotException incompatibilite = new IncompatibiliteRobotException("incompatible");

        assertEquals("hors périmètre", horsPerimetre.getMessage());
        assertSame(cause, horsPerimetreAvecCause.getCause());
        assertEquals("incompatible", incompatibilite.getMessage());
    }
}
