package fr.univlille.iut.s302.dysparus.ui.javafx;

import fr.univlille.iut.s302.dysparus.domain.Game;
import fr.univlille.iut.s302.dysparus.domain.Player;
import fr.univlille.iut.s302.dysparus.utils.Fxml;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.scene.control.TextField;
import javafx.scene.Node;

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
            try {
                Parent gameRoot = Fxml.loadWithLoader("ModeProgression.fxml", loader);

                ModeProgression controller = loader.getController();
                controller.set(this.game);

                stage.setScene(new Scene(gameRoot));
                stage.setTitle("Mode Progression");
                stage.show();
            }catch (Exception e) {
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
        try {
            Parent gameRoot = Fxml.loadWithLoader("ModeLibre.fxml", loader);

            ModeLibre controller = loader.getController();
            controller.set(this.game);

            stage.setScene(new Scene(gameRoot));
            stage.setTitle("Mode Libre");
            stage.show();
        }catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void startCoop(ActionEvent actionEvent) {
        Stage stage = (Stage) ((Node) actionEvent.getSource()).getScene().getWindow();
        this.game.removeAboObserver(this);
        FXMLLoader loader = new FXMLLoader();
        try {
            Parent gameRoot = Fxml.loadWithLoader("ModeCoop.fxml", loader);

            ModeCoop controller = loader.getController();
            controller.set(this.game);

            stage.setScene(new Scene(gameRoot));
            stage.setTitle("Mode Coopératif");
            stage.show();
        }catch (Exception e) {
            e.printStackTrace();
        }
    }


    @FXML
    public void quit(ActionEvent actionEvent) {
        Platform.exit();
    }
}
