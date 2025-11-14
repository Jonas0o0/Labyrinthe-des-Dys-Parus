package fr.univlille.iut.s302.dysparus.ui.javafx;

import fr.univlille.iut.s302.dysparus.App;
import fr.univlille.iut.s302.dysparus.domain.Game;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import javax.swing.*;
import java.io.File;
import java.net.URL;

public class MenuCoop implements View<Game> {

    private Game game;


    @Override
    public void update(Game game) {

    }

    @Override
    public void set(Game game) {
        this.game = game;
        game.addAboObserver(this);
        this.update(game);
    }

    @FXML
    public void goBack(ActionEvent actionEvent) {
        Stage stage = (Stage) ((Node) actionEvent.getSource()).getScene().getWindow();

        FXMLLoader loader = new FXMLLoader();
        String path = System.getProperty("user.dir") + File.separator + App.fxmlDir + File.separator + "StartPage.fxml";
        File fxmlFile = new File(path);
        if (!fxmlFile.exists()) {
            System.out.println("Le fichier FXML n'existe pas : " + path);
            System.exit(-1);
        }
        try {
            URL fxmlFileUrl = fxmlFile.toURI().toURL();
            loader.setLocation(fxmlFileUrl);
            Parent root = loader.load();

            StartPage controller = loader.getController();
            controller.set(this.game);

            Scene scene = new Scene(root);
            stage.setScene(scene);
            stage.setTitle("Bienvenue");
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

}
