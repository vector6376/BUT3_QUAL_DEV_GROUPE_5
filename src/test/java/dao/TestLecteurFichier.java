package dao;

import exceptions.LectureFichierException;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

public class TestLecteurFichier {

    @Rule
    public TemporaryFolder dossierTemporaire = new TemporaryFolder();

    private LecteurFichier lecteur;

    @Before
    public void initialiser() {
        lecteur = new LecteurFichier();
    }

    @Test
    public void testLireFichierTondeuseParDefaut() throws LectureFichierException {
        List<String> lignes = lecteur.lireLignes(LecteurFichier.CHEMIN_PAR_DEFAUT);
        assertFalse(lignes.isEmpty());
        assertEquals("5 5 1 2 N GAGAGAGAA 3 3 E AADAADADDA", lignes.get(0));
    }

    @Test
    public void testLireContenuConserveSautsDeLigne() throws IOException, LectureFichierException {
        File fichier = dossierTemporaire.newFile("multi_lignes.txt");
        Files.write(fichier.toPath(), Arrays.asList("5 5", "1 2 N", "GAGAGAGAA"), StandardCharsets.UTF_8);

        String contenu = lecteur.lireContenu(fichier.getAbsolutePath());
        String attendu = "5 5" + System.lineSeparator() + "1 2 N" + System.lineSeparator() + "GAGAGAGAA";
        assertEquals(attendu, contenu);
    }

    @Test
    public void testLireContenuDepuisPath() throws IOException, LectureFichierException {
        File fichier = dossierTemporaire.newFile("via_path.txt");
        Files.write(fichier.toPath(), Arrays.asList("DRONE 0 10 0 10 0 50", "0 0 0 N"), StandardCharsets.UTF_8);

        String contenu = lecteur.lireContenu(fichier.toPath());
        assertEquals("DRONE 0 10 0 10 0 50" + System.lineSeparator() + "0 0 0 N", contenu);
    }

    @Test
    public void testListeRetourneeEstNonModifiable() throws IOException, LectureFichierException {
        File fichier = dossierTemporaire.newFile("immuable.txt");
        Files.write(fichier.toPath(), Collections.singletonList("5 5"), StandardCharsets.UTF_8);

        List<String> lignes = lecteur.lireLignes(fichier.toPath());
        assertThrows(UnsupportedOperationException.class, () -> lignes.add("intrusion"));
    }

    @Test
    public void testCheminStringNullRefuse() {
        LectureFichierException e = assertThrows(
                LectureFichierException.class,
                () -> lecteur.lireLignes((String) null)
        );
        assertTrue(e.getMessage().toLowerCase(Locale.FRENCH).contains("null"));
    }

    @Test
    public void testCheminPathNullRefuse() {
        LectureFichierException e = assertThrows(
                LectureFichierException.class,
                () -> lecteur.lireLignes((Path) null)
        );
        assertTrue(e.getMessage().toLowerCase(Locale.FRENCH).contains("null"));
    }

    @Test
    public void testCheminVideRefuse() {
        LectureFichierException e1 = assertThrows(
                LectureFichierException.class,
                () -> lecteur.lireLignes("")
        );
        LectureFichierException e2 = assertThrows(
                LectureFichierException.class,
                () -> lecteur.lireLignes("   ")
        );
        assertTrue(e1.getMessage().toLowerCase(Locale.FRENCH).contains("vide"));
        assertTrue(e2.getMessage().toLowerCase(Locale.FRENCH).contains("vide"));
    }

    @Test
    public void testCheminInvalideRefuse() {
        LectureFichierException e = assertThrows(
                LectureFichierException.class,
                () -> lecteur.lireLignes("fichier\0invalide.txt")
        );
        assertTrue(e.getMessage().toLowerCase(Locale.FRENCH).contains("invalide"));
        assertNotNull(e.getCause());
    }

    @Test
    public void testFichierAbsentRefuse() {
        Path absent = dossierTemporaire.getRoot().toPath().resolve("inexistant.txt");
        LectureFichierException e = assertThrows(
                LectureFichierException.class,
                () -> lecteur.lireLignes(absent)
        );
        assertTrue(e.getMessage().toLowerCase(Locale.FRENCH).contains("introuvable"));
    }

    @Test
    public void testRepertoireRefuse() throws IOException {
        File repertoire = dossierTemporaire.newFolder("dossier");
        LectureFichierException e = assertThrows(
                LectureFichierException.class,
                () -> lecteur.lireLignes(repertoire.toPath())
        );
        assertTrue(e.getMessage().toLowerCase(Locale.FRENCH).contains("répertoire"));
    }

    @Test
    public void testFichierVideRefuse() throws IOException {
        File fichierVide = dossierTemporaire.newFile("vide.txt");
        LectureFichierException e = assertThrows(
                LectureFichierException.class,
                () -> lecteur.lireLignes(fichierVide.toPath())
        );
        assertTrue(e.getMessage().toLowerCase(Locale.FRENCH).contains("vide"));
    }

    @Test
    public void testFichierUniquementEspacesRefuse() throws IOException {
        File fichierBlanc = dossierTemporaire.newFile("blanc.txt");
        Files.write(fichierBlanc.toPath(), Arrays.asList("   ", "\t"), StandardCharsets.UTF_8);
        LectureFichierException e = assertThrows(
                LectureFichierException.class,
                () -> lecteur.lireLignes(fichierBlanc.toPath())
        );
        assertTrue(e.getMessage().toLowerCase(Locale.FRENCH).contains("vide"));
    }

    @Test
    public void testEncodageUtf8InvalideDeclencheLectureFichierException() throws IOException {
        File fichierCorrompu = dossierTemporaire.newFile("corrompu.txt");
        Files.write(fichierCorrompu.toPath(), new byte[]{(byte) 0xFF, (byte) 0xFE, (byte) 0xFD});

        LectureFichierException e = assertThrows(
                LectureFichierException.class,
                () -> lecteur.lireLignes(fichierCorrompu.toPath())
        );
        assertTrue(e.getMessage().contains("Impossible de lire"));
        assertNotNull(e.getCause());
    }
}