package start;

import dao.LecteurFichier;
import exceptions.LectureFichierException;

import java.util.logging.Level;
import java.util.logging.Logger;

public class ReadFile {

    private static final Logger LOGGER = Logger.getLogger(ReadFile.class.getName());

    public static void main(String[] args) {
        LecteurFichier lecteur = new LecteurFichier();
        String chemin = args.length > 0 ? args[0] : LecteurFichier.CHEMIN_PAR_DEFAUT;
        try {
            String contenu = lecteur.lireContenu(chemin);
            if (LOGGER.isLoggable(Level.INFO)) {
                LOGGER.log(Level.INFO, "{0}", contenu);
            }
        } catch (LectureFichierException e) {
            if (LOGGER.isLoggable(Level.SEVERE)) {
                LOGGER.log(Level.SEVERE, e.getMessage(), e);
            }
        }
    }
}