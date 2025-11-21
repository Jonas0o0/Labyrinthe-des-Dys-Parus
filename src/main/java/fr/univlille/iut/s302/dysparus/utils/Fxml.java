package fr.univlille.iut.s302.dysparus.utils;

import fr.univlille.iut.s302.dysparus.App;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.net.URL;

/**
 * Classe utilitaire pour le chargement des fichiers FXML.
 * Simplifie le processus de chargement d'une vue à partir de son fichier FXML.
 */
public class Fxml {
    /**
     * Charge une vue à partir d'un fichier FXML.
     * @param fileName Le nom du fichier FXML (ex: "MaVue.fxml").
     * @return Le nœud racine (Parent) de la vue chargée.
     * @throws IOException si le fichier FXML n'est pas trouvé ou ne peut pas être chargé.
     */
    public static Parent load(String fileName) throws IOException {
        URL fxmlFile = Fxml.class.getResource(File.separator + App.fxmlDir + File.separator + fileName);

        if (fxmlFile == null) {
            throw new FileNotFoundException("FXML introuvable: " + fileName);
        }

        FXMLLoader loader = new FXMLLoader(fxmlFile);
        return loader.load();
    }

    /**
     * Charge une vue à partir d'un fichier FXML en utilisant une instance de FXMLLoader fournie.
     * Cette méthode est utile lorsque l'on a besoin d'accéder au contrôleur de la vue après le chargement.
     * @param fileName Le nom du fichier FXML.
     * @param loader L'instance de FXMLLoader à utiliser pour le chargement.
     * @return Le nœud racine (Parent) de la vue chargée.
     * @throws IOException si le fichier FXML n'est pas trouvé ou ne peut pas être chargé.
     */
    public static Parent loadWithLoader(String fileName, FXMLLoader loader) throws IOException {
        URL fxmlFile = Fxml.class.getResource(File.separator + App.fxmlDir + File.separator + fileName);
        if (fxmlFile == null) {
            throw new FileNotFoundException("FXML introuvable: " + fileName);
        }

        loader.setLocation(fxmlFile);
        return loader.load();
    }
}
