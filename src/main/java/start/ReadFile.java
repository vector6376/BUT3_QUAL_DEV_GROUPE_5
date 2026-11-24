package start;

import java.io.FileNotFoundException;
import java.util.logging.Level;
import java.util.logging.Logger;

import dao.FileReader;

public class ReadFile {
    private static final Logger LOGGER = Logger.getLogger(ReadFile.class.getName());

	public static void main(String[] args) {
		FileReader reader = new FileReader();
		try {
			if (LOGGER.isLoggable(Level.INFO)) {
				LOGGER.log(Level.INFO, "{0}", reader.read());
			}
		} catch (FileNotFoundException e) {
			LOGGER.log(Level.SEVERE, "Impossible de lire le fichier", e);
		}
	}
}
