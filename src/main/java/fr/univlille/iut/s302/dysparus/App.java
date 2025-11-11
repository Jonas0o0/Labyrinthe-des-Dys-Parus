package fr.univlille.iut.s302.dysparus;
import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.util.Map;

import fr.univlille.iut.s302.dysparus.domain.Game;
import fr.univlille.iut.s302.dysparus.ui.javafx.*;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;


public class App extends Application {
    public static String fxmlDir;
    public static String vue;
    public Game game;
    public static final Map<String, String> vueMap = Map.of(
            "1", "OmniVue",
            "2", "FogVue",
            "3", "LocalVue"
    );


    public void start(Stage stage) throws IOException {
        this.game = new Game();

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

        StartPage controller = loader.getController();
        controller.setGame(this.game);

        Scene scene = new Scene(root);
        stage.setScene(scene);
        stage.setTitle("Bienvenue");
        stage.show();
    }

    @Override
    public void stop() {
        try {
            if (game != null && game.getPlayer() != null) {
                this.game.save();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        System.out.println("Bip... Bop... BiliBoup...");
    }


    public static void main(String[] args) {

        try {
            fxmlDir = args[0];
            vue = args[1];
        } catch (ArrayIndexOutOfBoundsException e) {
            fxmlDir = "src"+File.separator+"main"+File.separator+"resources" + File.separator + "fxml";
            vue = "FogVue";
        }
        Application.launch(args);
    }

}
