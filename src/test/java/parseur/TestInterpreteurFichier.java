package parseur;

import dao.LecteurFichier;
import enumerations.EDirection;
import enumerations.EModeDeplacement;
import exceptions.FormatFichierException;
import exceptions.LectureFichierException;
import modele.Position3D;
import org.junit.Before;
import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

public class TestInterpreteurFichier {

    private InterpreteurFichier interpreteur;

    @Before
    public void initialiser() {
        interpreteur = new InterpreteurFichier();
    }

    @Test
    public void testAncienFormatTondeuseTxt() throws LectureFichierException, FormatFichierException {
        List<String> lignes = new LecteurFichier().lireLignes(LecteurFichier.CHEMIN_PAR_DEFAUT);
        List<ProgrammeRobot> programmes = interpreteur.interpreter(lignes);

        assertEquals(2, programmes.size());
        assertEquals("TONDEUSE", programmes.get(0).getType());
        assertEquals(EModeDeplacement.STANDARD, programmes.get(0).getMode());
        assertEquals(new Position3D(1, 2, 0), programmes.get(0).getPositionInitiale());
        assertEquals(EDirection.NORTH, programmes.get(0).getOrientation());
        assertEquals(9, programmes.get(0).getInstructions().size());

        assertEquals(new Position3D(3, 3, 0), programmes.get(1).getPositionInitiale());
        assertEquals(EDirection.EAST, programmes.get(1).getOrientation());
        assertEquals(10, programmes.get(1).getInstructions().size());
    }

    @Test
    public void testNouveauFormatMultiRobotsAvecCommentaires() throws FormatFichierException {
        List<String> lignes = Arrays.asList(
                "# Commentaire initial",
                "",
                "TONDEUSE 5 5 RAPIDE",
                "1 2 N",
                "AGD",
                "",
                "ASPIRATEUR 4 4",
                "0 0 E",
                "AAD",
                "",
                "DRONE 0 5 0 5 0 3",
                "1 1 0 N",
                "DECOLLER",
                "MONTER 2",
                "DESCENDRE 1",
                "HORIZONTAL 1 0",
                "DIAGONAL 1 1 0",
                "ALLER 3 3 2",
                "STATIONNAIRE",
                "TOURNER",
                "RETOUR",
                "ATTERRIR"
        );
        List<ProgrammeRobot> programmes = interpreteur.interpreter(lignes);

        assertEquals(3, programmes.size());
        assertEquals("TONDEUSE", programmes.get(0).getType());
        assertEquals(EModeDeplacement.RAPIDE, programmes.get(0).getMode());
        assertEquals("ASPIRATEUR", programmes.get(1).getType());
        assertEquals("DRONE", programmes.get(2).getType());
        assertEquals(10, programmes.get(2).getInstructions().size());
    }

    @Test
    public void testTypeRobotInconnuRefuse() {
        List<String> lignes = Arrays.asList("SOUS_MARIN 5 5", "1 1 N", "AAA");
        FormatFichierException e = assertThrows(
                FormatFichierException.class,
                () -> interpreteur.interpreter(lignes)
        );
        assertTrue(e.getMessage().contains("Ligne 1"));
        assertTrue(e.getMessage().contains("inconnu"));
    }

    @Test
    public void testInstructionIncompatibleAvecTondeuseRefusee() {
        List<String> lignes = Arrays.asList("TONDEUSE 5 5", "1 2 N", "DECOLLER");
        FormatFichierException e = assertThrows(
                FormatFichierException.class,
                () -> interpreteur.interpreter(lignes)
        );
        assertTrue(e.getMessage().contains("incompatible"));
    }

    @Test
    public void testInstructionIncompatibleAvecDroneRefusee() {
        List<String> lignes = Arrays.asList("DRONE 0 5 0 5 0 3", "1 1 0 N", "AGD");
        FormatFichierException e = assertThrows(
                FormatFichierException.class,
                () -> interpreteur.interpreter(lignes)
        );
        assertTrue(e.getMessage().contains("incompatible"));
    }

    @Test
    public void testInstructionInconnueTondeuseRefusee() {
        List<String> lignes = Arrays.asList("TONDEUSE 5 5", "1 2 N", "AXD");
        FormatFichierException e = assertThrows(
                FormatFichierException.class,
                () -> interpreteur.interpreter(lignes)
        );
        assertTrue(e.getMessage().contains("inconnue"));
    }

    @Test
    public void testInstructionInconnueDroneRefusee() {
        List<String> lignes = Arrays.asList("DRONE 0 5 0 5 0 3", "1 1 0 N", "SAUTER 2");
        FormatFichierException e = assertThrows(
                FormatFichierException.class,
                () -> interpreteur.interpreter(lignes)
        );
        assertTrue(e.getMessage().contains("inconnue"));
    }

    @Test
    public void testParametreEntierInvalideRefuse() {
        List<String> lignes = Arrays.asList("DRONE 0 5 0 5 0 3", "1 1 0 N", "MONTER ABC");
        FormatFichierException e = assertThrows(
                FormatFichierException.class,
                () -> interpreteur.interpreter(lignes)
        );
        assertTrue(e.getMessage().contains("invalide"));
    }

    @Test
    public void testPerimetreIncoherentRefuse() {
        List<String> lignes = Arrays.asList("DRONE 5 0 0 5 0 3", "1 1 0 N", "DECOLLER");
        FormatFichierException e = assertThrows(
                FormatFichierException.class,
                () -> interpreteur.interpreter(lignes)
        );
        assertTrue(e.getMessage().contains("incohérentes"));
    }

    @Test
    public void testOrientationInconnueRefusee() {
        List<String> lignes = Arrays.asList("TONDEUSE 5 5", "1 2 Z", "A");
        FormatFichierException e = assertThrows(
                FormatFichierException.class,
                () -> interpreteur.interpreter(lignes)
        );
        assertTrue(e.getMessage().contains("orientation"));
    }

    @Test
    public void testFichierUniquementCommentairesRefuse() {
        List<String> lignes = Collections.singletonList("# seulement un commentaire");
        FormatFichierException e = assertThrows(
                FormatFichierException.class,
                () -> interpreteur.interpreter(lignes)
        );
        assertTrue(e.getMessage().contains("aucune instruction"));
    }

    @Test
    public void testPositionInitialeManquanteRefusee() {
        List<String> lignes = Collections.singletonList("TONDEUSE 5 5");
        FormatFichierException e = assertThrows(
                FormatFichierException.class,
                () -> interpreteur.interpreter(lignes)
        );
        assertTrue(e.getMessage().contains("manquante"));
    }
}
