package fr.univlille.iut.s302.dysparus.utils;

import fr.univlille.iut.s302.dysparus.App;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;

public class Fxml {
    public static Parent load(String fileName) throws IOException {
        String path = System.getProperty("user.dir") + File.separator + App.fxmlDir + File.separator + fileName;
        File fxmlFile = new File(path);

        if (!fxmlFile.exists()) {
            throw new FileNotFoundException("Le fichier FXML n'existe pas : " + path);
        }

        FXMLLoader loader = new FXMLLoader(fxmlFile.toURI().toURL());
        return loader.load();
    }

    public static Parent loadWithLoader(String fileName, FXMLLoader loader) throws IOException {
        String path = System.getProperty("user.dir") + File.separator + App.fxmlDir + File.separator + fileName;
        File fxmlFile = new File(path);

        if (!fxmlFile.exists()) {
            throw new FileNotFoundException("Le fichier FXML n'existe pas : " + path);
        }

        loader.setLocation(fxmlFile.toURI().toURL());
        return loader.load();
    }
}
