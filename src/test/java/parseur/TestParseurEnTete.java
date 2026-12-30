package parseur;

import enumerations.EModeDeplacement;
import exceptions.FormatFichierException;
import org.junit.Test;

import static org.junit.Assert.*;

public class TestParseurEnTete {

    private final ParseurEnTete parseur = new ParseurEnTete();

    @Test
    public void tondeuseUtiliseLeModeStandardParDefaut() throws FormatFichierException {
        assertEquals(EModeDeplacement.STANDARD, parseur.parserEnTete("TONDEUSE 4 5", 1).getMode());
    }

    @Test
    public void droneAccepteDesBornesValides() throws FormatFichierException {
        ParseurEnTete.EnTeteRobot enTete = parseur.parserEnTete("DRONE -2 5 0 6 0 3", 1);

        assertTrue(enTete.estDrone());
        assertEquals(-2, enTete.getPerimetre().getMinX());
        assertEquals(3, enTete.getPerimetre().getMaxZ());
    }

    @Test
    public void altitudeMinimaleNegativeProduitUneErreurDeFormat() {
        FormatFichierException erreur = assertThrows(FormatFichierException.class,
                () -> parseur.parserEnTete("DRONE 0 5 0 5 -1 3", 4));

        assertTrue(erreur.getMessage().contains("Ligne 4"));
        assertTrue(erreur.getMessage().contains("minZ"));
    }

    @Test
    public void refuseUnModeEtDesDimensionsInvalides() {
        assertThrows(FormatFichierException.class, () -> parseur.parserEnTete("TONDEUSE 4 5 LENT", 1));
        assertThrows(FormatFichierException.class, () -> parseur.parserEnTete("ASPIRATEUR -1 5", 1));
        assertThrows(FormatFichierException.class, () -> parseur.parserEnTete("DRONE 0 5", 1));
        assertThrows(FormatFichierException.class, () -> parseur.parserEnTete("", 1));
    }
}
