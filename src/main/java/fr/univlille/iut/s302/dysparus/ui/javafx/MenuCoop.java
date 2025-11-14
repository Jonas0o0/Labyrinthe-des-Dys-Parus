package fr.univlille.iut.s302.dysparus.ui.javafx;

import fr.univlille.iut.s302.dysparus.App;
import fr.univlille.iut.s302.dysparus.domain.Coop;
import fr.univlille.iut.s302.dysparus.domain.Game;
import fr.univlille.iut.s302.dysparus.network.Guest;
import fr.univlille.iut.s302.dysparus.network.Host;
import fr.univlille.iut.s302.dysparus.network.Network;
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
import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.net.URL;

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
            Parent loadingRoot = loadFXML("LoadingPane.fxml");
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
                    Parent gameRoot = loadFXMLWithLoader("GamePane.fxml", loader);

                    GamePane controller = loader.getController();
                    controller.set(currentGame);

                    stage.setScene(new Scene(gameRoot));
                    stage.setTitle("Mode Progression");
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

    private Parent loadFXML(String fileName) throws IOException {
        String path = System.getProperty("user.dir") + File.separator + App.fxmlDir + File.separator + fileName;
        File fxmlFile = new File(path);

        if (!fxmlFile.exists()) {
            throw new FileNotFoundException("Le fichier FXML n'existe pas : " + path);
        }

        FXMLLoader loader = new FXMLLoader(fxmlFile.toURI().toURL());
        return loader.load();
    }

    private Parent loadFXMLWithLoader(String fileName, FXMLLoader loader) throws IOException {
        String path = System.getProperty("user.dir") + File.separator + App.fxmlDir + File.separator + fileName;
        File fxmlFile = new File(path);

        if (!fxmlFile.exists()) {
            throw new FileNotFoundException("Le fichier FXML n'existe pas : " + path);
        }

        loader.setLocation(fxmlFile.toURI().toURL());
        return loader.load();
    }

    @FXML
    public void goBack(ActionEvent actionEvent) {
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

            ModeCoop controller = loader.getController();
            controller.set(new Game());

            Scene scene = new Scene(root);
            stage.setScene(scene);
            stage.setTitle("Mode Coop");
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

}
