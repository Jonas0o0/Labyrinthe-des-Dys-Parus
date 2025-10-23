package fr.univlille.iut.s302.dysparus;
import java.io.File;
import java.io.IOException;
import java.net.URL;

import fr.univlille.iut.s302.dysparus.ui.javafx.View;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;


public class App extends Application {
    public static String fxmlDir;
    public static View vue;

    public void start(Stage stage) throws IOException {
        FXMLLoader loader = new FXMLLoader();
        String path = System.getProperty("user.dir") + File.separator + fxmlDir + File.separator + "StartPage.fxml";
        File fxmlFile = new File(path);
        if (!fxmlFile.exists()) {
            System.out.println("Le fichier FXML n'existe pas : " + path);
            System.exit(-1);
        }
        URL fxmlFileUrl = fxmlFile.toURI().toURL();
        loader.setLocation(fxmlFileUrl);
        Parent root = loader.load();

        Scene scene = new Scene(root);
        stage.setScene(scene);
        stage.setTitle("Bienvenue");
        stage.show();
    }


    public static void main(String[] args) {
        try {
            fxmlDir = args[0];
            //vue = args[1]
        } catch (ArrayIndexOutOfBoundsException e) {
            fxmlDir = "src"+File.separator+"main"+File.separator+"resources" + File.separator + "fxml";
            //vue = null;
        }
        Application.launch(args);
    }

}
