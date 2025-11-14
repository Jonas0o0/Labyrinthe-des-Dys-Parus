package fr.univlille.iut.s302.dysparus.ui.javafx;

import fr.univlille.iut.s302.dysparus.App;
import fr.univlille.iut.s302.dysparus.domain.Game;
import fr.univlille.iut.s302.dysparus.domain.Player;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.scene.control.TextField;
import javafx.scene.Node;

import java.io.File;
import java.io.IOException;
import java.net.URL;

public class StartPage implements View<Game>{

    private Game game;

    @FXML
    private TextField pseudo;

    public void set(Game game) {
        this.game = game;
        game.addAboObserver(this);
        this.update(game);
    }

    public void update(Game game) {
        if (game.getPlayer() != null){
            pseudo.setText(game.getPlayer().getNickname());
        }
    }

    @FXML
    public void play(ActionEvent actionEvent) {
        String pseudoValide = "^[a-zA-Z0-9_]{3,15}$";
        String pseudo = this.pseudo.getText();
        if (pseudo.matches(pseudoValide)){
            this.game.setPlayer(new Player(pseudo));
            this.game.removeAboObserver(this);
            Stage stage = (Stage) ((Node) actionEvent.getSource()).getScene().getWindow();

            FXMLLoader loader = new FXMLLoader();
            String path = System.getProperty("user.dir") + File.separator + App.fxmlDir + File.separator + "ModeProgression.fxml";
            File fxmlFile = new File(path);
            if (!fxmlFile.exists()) {
                System.out.println("Le fichier FXML n'existe pas : " + path);
                System.exit(-1);
            }
            try {
                URL fxmlFileUrl = fxmlFile.toURI().toURL();
                loader.setLocation(fxmlFileUrl);
                Parent root = loader.load();

                ModeProgression controller = loader.getController(); // <- type correct
                controller.set(this.game);

                Scene scene = new Scene(root);
                stage.setScene(scene);
                stage.setTitle("Mode Progression");
                stage.show();
            } catch (IOException e) {
                e.printStackTrace();
            }
        } else {
            AlertPopup.show("Pseudo invalide","Votre pseudo doit contenir entre 3 et 15 caractères et ne peut contenir que des lettres et des chiffres");
        }
    }

    @FXML
    public void startFreePlay(ActionEvent actionEvent) {
        Stage stage = (Stage) ((Node) actionEvent.getSource()).getScene().getWindow();
        this.game.removeAboObserver(this);
        FXMLLoader loader = new FXMLLoader();
        String path = System.getProperty("user.dir") + File.separator + App.fxmlDir + File.separator + "ModeLibre.fxml";
        File fxmlFile = new File(path);
        if (!fxmlFile.exists()) {
            System.out.println("Le fichier FXML n'existe pas : " + path);
            System.exit(-1);
        }
        try {
            URL fxmlFileUrl = fxmlFile.toURI().toURL();
            loader.setLocation(fxmlFileUrl);
            Parent root = loader.load();

            ModeLibre controller = loader.getController(); // <- type correct
            controller.set(this.game);

            Scene scene = new Scene(root);
            stage.setScene(scene);
            stage.setTitle("Mode Libre");
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void startCoop(ActionEvent actionEvent) {
        Stage stage = (Stage) ((Node) actionEvent.getSource()).getScene().getWindow();
        this.game.removeAboObserver(this);
        FXMLLoader loader = new FXMLLoader();
        String path = System.getProperty("user.dir") + File.separator + App.fxmlDir + File.separator + "ModeCoop.fxml";
        File fxmlFile = new File(path);
        if (!fxmlFile.exists()) {
            System.out.println("Le fichier FXML n'existe pas : " + path);
            System.exit(-1);
        }
        try {
            URL fxmlFileUrl = fxmlFile.toURI().toURL();
            loader.setLocation(fxmlFileUrl);
            Parent root = loader.load();

            MenuCoop controller = loader.getController(); // <- type correct
            controller.set(this.game);

            Scene scene = new Scene(root);
            stage.setScene(scene);
            stage.setTitle("Mode Coopératif");
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }


    @FXML
    public void quit(ActionEvent actionEvent) {
        Platform.exit();
    }
}
