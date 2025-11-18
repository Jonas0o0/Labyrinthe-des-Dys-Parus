package fr.univlille.iut.s302.dysparus.ui.javafx;

import fr.univlille.iut.s302.dysparus.domain.Coop;
import fr.univlille.iut.s302.dysparus.domain.Game;
import fr.univlille.iut.s302.dysparus.network.Guest;
import fr.univlille.iut.s302.dysparus.network.Host;
import fr.univlille.iut.s302.dysparus.network.Network;
import fr.univlille.iut.s302.dysparus.utils.Fxml;
import fr.univlille.iut.s302.dysparus.utils.IP;
import fr.univlille.iut.s302.dysparus.utils.Request;

import javafx.concurrent.Task;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.text.Text;
import javafx.stage.Stage;

import javax.swing.*;

public class MenuCoop implements View<Coop> {

    private Coop game;

    @FXML
    Text title;

    @FXML
    TextField pseudo, ip_host;

    @FXML
    Button joinButton;

    @Override
    public void update(Coop game) {
        if (this.game.isHost()) {
            title.setText("HÉBERGER");
            ip_host.setText("Ton ip : "+ IP.getLocalIPv4());
            ip_host.setDisable(true);
            joinButton.setText("HÉBERGER");
        }else{
            title.setText("REJOINDRE");
            ip_host.setDisable(false);
            joinButton.setText("REJOINDRE");
        }
    }

    @Override
    public void set(Coop game) {
        this.game = game;
        game.addAboObserver(this);
        this.update(game);
    }

    @FXML
    public void join(ActionEvent actionEvent) {
        Stage stage = (Stage) joinButton.getScene().getWindow();
        Coop currentGame = this.game;
        String ip = ip_host.getText();

        try {
            // Charger l'écran de chargement
            Parent loadingRoot = Fxml.load("LoadingPane.fxml");
            stage.setScene(new Scene(loadingRoot));
            stage.setTitle("Chargement");
            stage.show();

            // Tâche de fond
            Task<Void> gameTask = new Task<>() {
                @Override
                protected Void call() throws Exception {
                    Network network = currentGame.getNetwork();

                    if (currentGame.isHost()) {
                        ((Host) network).start();
                    } else {
                        ((Guest) network).start(ip);
                    }

                    // ⚠ Au lieu d'une boucle vide, on met un wait propre
                    while (!currentGame.getLoad()) {
                        Thread.sleep(10);
                    }

                    if (!currentGame.isHost()) {
                        network.envoyer(Request.toString(true));
                    }

                    return null;
                }
            };

            // Quand la tâche finit
            gameTask.setOnSucceeded(e -> {
                try {
                    FXMLLoader loader = new FXMLLoader();
                    Parent gameRoot = Fxml.loadWithLoader("GamePane.fxml", loader);

                    GamePane controller = loader.getController();
                    controller.set(currentGame);
                    controller.set(game);

                    stage.setScene(new Scene(gameRoot));
                    stage.setTitle("Mode Coop");
                    stage.show();
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            });

            new Thread(gameTask).start();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    public void goBack(ActionEvent actionEvent) {
        Stage stage = (Stage) ((Node) actionEvent.getSource()).getScene().getWindow();
        this.game.removeAboObserver(this);
        FXMLLoader loader = new FXMLLoader();
        try {
            Parent gameRoot = Fxml.loadWithLoader("ModeCoop.fxml", loader);

            ModeCoop controller = loader.getController();
            controller.set(new Game());

            stage.setScene(new Scene(gameRoot));
            stage.setTitle("Mode Progression");
            stage.show();
        }catch (Exception e) {
            e.printStackTrace();
        }
    }

}
