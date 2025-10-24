package fr.univlille.iut.s302.dysparus.ui.javafx;

import fr.univlille.iut.s302.dysparus.App;
import fr.univlille.iut.s302.dysparus.domain.Game;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.layout.VBox;

import java.io.File;
import java.net.URL;

public class GamePane implements View{

    private Game game;

    @FXML
    private VBox rootVBox;

    @Override
    public void setGame(Game game) {
        this.game = game;
        this.game.addAboObserver(this);
        this.update(this.game);
    }

    public void setModeProgression() {
        FXMLLoader progressionLoader = new FXMLLoader(getClass().getResource("/fxml/ProgressionPane.fxml"));
        Parent progressionPane = progressionLoader.load();
        ProgressionPaneController progressionController = progressionLoader.getController();

        // Charger OmniVuePane.fxml
        FXMLLoader omniLoader = new FXMLLoader(getClass().getResource("/fxml/OmniVuePane.fxml"));
        Parent omniPane = omniLoader.load();
        OmniVueController omniController = omniLoader.getController();

        // Si besoin, passe le game aux sous-contrôleurs
        progressionController.setGame(game);
        omniController.setGame(game);

        // Ajoute les deux sous-panes dans la VBox
        rootVBox.getChildren().addAll(progressionPane, omniPane);
    }

    public void setModeLibre(){

    }

    public void setVue(){
        FXMLLoader loader = new FXMLLoader();
        String path;
        if (App.vue = "vue1"){
            path = System.getProperty("user.dir") + File.separator + App.fxmlDir + File.separator + "OmniVuePane.fxml";
        }else{
            path = System.getProperty("user.dir") + File.separator + App.fxmlDir + File.separator + "ProgressionPane.fxml";
        }

        File fxmlFile = new File(path);
        if (!fxmlFile.exists()) {
            System.out.println("Le fichier FXML n'existe pas : " + path);
            System.exit(-1);
        }
        try {
            URL fxmlFileUrl = fxmlFile.toURI().toURL();
            loader.setLocation(fxmlFileUrl);
            Parent root = loader.load();

            GamePane controller = loader.getController();
            controller.setGame(this.game);
            controller.setModeProgression();

            Scene scene = new Scene(root);
            stage.setScene(scene);
            stage.setTitle("Mode Progression");
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void update(Game model) {

    }
}
