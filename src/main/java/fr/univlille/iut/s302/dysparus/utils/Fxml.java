package fr.univlille.iut.s302.dysparus.utils;

import fr.univlille.iut.s302.dysparus.App;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.net.URL;

public class Fxml {
    public static Parent load(String fileName) throws IOException {
        URL fxmlFile = Fxml.class.getResource(File.separator + App.fxmlDir + File.separator + fileName);

        if (fxmlFile == null) {
            throw new FileNotFoundException("FXML introuvable: " + fileName);
        }

        FXMLLoader loader = new FXMLLoader(fxmlFile);
        return loader.load();
    }

    public static Parent loadWithLoader(String fileName, FXMLLoader loader) throws IOException {
        URL fxmlFile = Fxml.class.getResource(File.separator + App.fxmlDir + File.separator + fileName);
        System.out.println("URL trouvée = " + fxmlFile);
        if (fxmlFile == null) {
            throw new FileNotFoundException("FXML introuvable: " + fileName);
        }

        loader.setLocation(fxmlFile);
        return loader.load();
    }
}
