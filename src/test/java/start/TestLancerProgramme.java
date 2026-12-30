package start;

import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

import static org.junit.Assert.*;

public class TestLancerProgramme {

    @Rule
    public TemporaryFolder dossier = new TemporaryFolder();

    @Test
    public void executeUneMissionDrone() throws Exception {
        ByteArrayOutputStream sortie = new ByteArrayOutputStream();
        ByteArrayOutputStream erreurs = new ByteArrayOutputStream();

        int resultat = LancerProgramme.lancer("src/main/resources/demos/drone_mission.txt",
                new PrintStream(sortie, true, "UTF-8"), new PrintStream(erreurs, true, "UTF-8"));

        assertEquals(0, resultat);
        assertTrue(sortie.toString("UTF-8").contains("DRONE x=1 y=1 z=0"));
        assertEquals(0, erreurs.size());
    }

    @Test
    public void respecteLeModeRapideDuFichier() throws Exception {
        File fichier = dossier.newFile("tondeuse.txt");
        Files.write(fichier.toPath(), "TONDEUSE 5 5 RAPIDE\n1 2 E\nA\n".getBytes(StandardCharsets.UTF_8));
        ByteArrayOutputStream sortie = new ByteArrayOutputStream();
        ByteArrayOutputStream erreurs = new ByteArrayOutputStream();

        int resultat = LancerProgramme.lancer(fichier.getPath(),
                new PrintStream(sortie, true, "UTF-8"), new PrintStream(erreurs, true, "UTF-8"));

        assertEquals(0, resultat);
        assertTrue(sortie.toString("UTF-8").contains("X = 3, Y = 2"));
        assertEquals(0, erreurs.size());
    }

    @Test
    public void signaleUnFichierAbsent() throws Exception {
        ByteArrayOutputStream sortie = new ByteArrayOutputStream();
        ByteArrayOutputStream erreurs = new ByteArrayOutputStream();

        int resultat = LancerProgramme.lancer(new File(dossier.getRoot(), "absent.txt").getPath(),
                new PrintStream(sortie, true, "UTF-8"), new PrintStream(erreurs, true, "UTF-8"));

        assertEquals(1, resultat);
        assertTrue(erreurs.toString("UTF-8").contains("introuvable"));
        assertEquals(0, sortie.size());
    }

    @Test
    public void executeUnAspirateur() throws Exception {
        ByteArrayOutputStream sortie = new ByteArrayOutputStream();
        ByteArrayOutputStream erreurs = new ByteArrayOutputStream();

        int resultat = LancerProgramme.lancer("src/main/resources/demos/aspirateur_demo.txt",
                new PrintStream(sortie, true, "UTF-8"), new PrintStream(erreurs, true, "UTF-8"));

        assertEquals(0, resultat);
        assertTrue(sortie.toString("UTF-8").contains("ASPIRATEUR"));
        assertEquals(0, erreurs.size());
    }

    @Test
    public void signaleUneErreurDeFormatEtUneErreurExecution() throws Exception {
        File fichier = dossier.newFile("programme.txt");
        ByteArrayOutputStream sortie = new ByteArrayOutputStream();
        ByteArrayOutputStream erreurs = new ByteArrayOutputStream();
        PrintStream fluxSortie = new PrintStream(sortie, true, "UTF-8");
        PrintStream fluxErreurs = new PrintStream(erreurs, true, "UTF-8");

        Files.write(fichier.toPath(), "ROBOT 1 1\n".getBytes(StandardCharsets.UTF_8));
        assertEquals(1, LancerProgramme.lancer(fichier.getPath(), fluxSortie, fluxErreurs));
        assertTrue(erreurs.toString("UTF-8").contains("Ligne 1"));

        erreurs.reset();
        Files.write(fichier.toPath(), "TONDEUSE 1 1\n0 0 N\nA\n".getBytes(StandardCharsets.UTF_8));
        assertEquals(1, LancerProgramme.lancer(fichier.getPath(), fluxSortie, fluxErreurs));
        assertTrue(erreurs.toString("UTF-8").contains("instruction 1"));
    }

    @Test
    public void pointEntreeUtiliseLeFichierParDefautOuLeCheminFourni() throws Exception {
        PrintStream sortieOriginale = System.out;
        ByteArrayOutputStream sortie = new ByteArrayOutputStream();
        try {
            System.setOut(new PrintStream(sortie, true, "UTF-8"));
            LancerProgramme.main(new String[0]);
            assertTrue(sortie.toString("UTF-8").contains("TONDEUSE"));
            sortie.reset();
            LancerProgramme.main(new String[] {"src/main/resources/demos/drone_mission.txt"});
            assertTrue(sortie.toString("UTF-8").contains("DRONE"));
        } finally {
            System.setOut(sortieOriginale);
        }
    }
}
