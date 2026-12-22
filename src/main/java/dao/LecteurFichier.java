package dao;

import exceptions.LectureFichierException;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class LecteurFichier {

    public static final String CHEMIN_PAR_DEFAUT = "src/main/resources/tondeuse.txt";

    public List<String> lireLignes(String cheminFichier) throws LectureFichierException {
        if (cheminFichier == null || cheminFichier.trim().isEmpty()) {
            throw new LectureFichierException("Le chemin du fichier de paramétrage est null ou vide.");
        }
        try {
            return lireLignes(Paths.get(cheminFichier));
        } catch (InvalidPathException e) {
            throw new LectureFichierException("Le chemin du fichier de paramétrage est invalide : " + cheminFichier, e);
        }
    }

    public List<String> lireLignes(Path fichier) throws LectureFichierException {
        verifierAccessibilite(fichier);
        List<String> lignes = new ArrayList<>();
        boolean contenuVide = true;

        try (BufferedReader lecteur = Files.newBufferedReader(fichier, StandardCharsets.UTF_8)) {
            String ligne;
            while ((ligne = lecteur.readLine()) != null) {
                lignes.add(ligne);
                if (contenuVide && !ligne.trim().isEmpty()) {
                    contenuVide = false;
                }
            }
        } catch (IOException e) {
            throw new LectureFichierException("Impossible de lire le fichier de paramétrage : " + fichier, e);
        }

        if (contenuVide) {
            throw new LectureFichierException("Le fichier de paramétrage est vide : " + fichier);
        }
        return Collections.unmodifiableList(lignes);
    }

    public String lireContenu(String cheminFichier) throws LectureFichierException {
        return String.join(System.lineSeparator(), lireLignes(cheminFichier));
    }

    public String lireContenu(Path fichier) throws LectureFichierException {
        return String.join(System.lineSeparator(), lireLignes(fichier));
    }

    private void verifierAccessibilite(Path fichier) throws LectureFichierException {
        if (fichier == null) {
            throw new LectureFichierException("Le chemin du fichier de paramétrage est null.");
        }
        if (Files.notExists(fichier)) {
            throw new LectureFichierException("Fichier de paramétrage introuvable : " + fichier);
        }
        if (Files.isDirectory(fichier)) {
            throw new LectureFichierException("Le chemin indiqué désigne un répertoire et non un fichier : " + fichier);
        }
        if (!Files.isReadable(fichier)) {
            throw new LectureFichierException("Fichier de paramétrage inaccessible en lecture : " + fichier);
        }
    }
}