package fr.univlille.iut.s302.dysparus;
import java.io.IOException;
import fr.univlille.iut.s302.dysparus.domain.Game;
import fr.univlille.iut.s302.dysparus.ui.javafx.*;
import fr.univlille.iut.s302.dysparus.utils.Fxml;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;


public class App extends Application {
    public static String fxmlDir;
    public static String vue;
    public Game game;


    public void start(Stage stage) throws IOException {
        this.game = new Game();

        FXMLLoader loader = new FXMLLoader();
        try {
            Parent gameRoot = Fxml.loadWithLoader("StartPage.fxml", loader);

            StartPage controller = loader.getController();
            controller.set(this.game);

            stage.setScene(new Scene(gameRoot));
            stage.setTitle("Bienvenue");
            stage.show();
        }catch (Exception e) {
            e.printStackTrace();
        }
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
            fxmlDir = "fxml";
            vue = "FogVue";
        }
        Application.launch(args);
    }

}
