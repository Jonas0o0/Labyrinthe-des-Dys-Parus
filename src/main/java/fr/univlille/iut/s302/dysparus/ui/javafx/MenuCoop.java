package fr.univlille.iut.s302.dysparus.ui.javafx;

import fr.univlille.iut.s302.dysparus.App;
import fr.univlille.iut.s302.dysparus.domain.Coop;
import fr.univlille.iut.s302.dysparus.domain.Game;
import fr.univlille.iut.s302.dysparus.network.Guest;
import fr.univlille.iut.s302.dysparus.network.Host;
import fr.univlille.iut.s302.dysparus.utils.IP;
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
    public void join(ActionEvent actionEvent){
        Stage stage = (Stage) joinButton.getScene().getWindow();
        Coop currentGame = this.game;
        String ip = this.ip_host.getText();
        try {
            FXMLLoader loader = new FXMLLoader();
            String path = System.getProperty("user.dir") + File.separator + App.fxmlDir + File.separator + "LoadingPane.fxml";
            File fxmlFile = new File(path);
            if (!fxmlFile.exists()) {
                System.out.println("Le fichier FXML n'existe pas : " + path);
                System.exit(-1);
            }
            try {
                URL fxmlFileUrl = fxmlFile.toURI().toURL();
                loader.setLocation(fxmlFileUrl);
                Parent root = loader.load();

                Scene scene = new Scene(root);
                stage.setScene(scene);
                stage.setTitle("Chargement");
                stage.show();
            } catch (Exception e) {
                e.printStackTrace();
            }

            // 2️⃣ Lancer Game.launch() dans une tâche
            Task<Void> gameTask = new Task<>() {
                @Override
                protected Void call() throws Exception {
                    if (currentGame.isHost()){
                        Host h = (Host) currentGame.getNetwork();
                        h.start();
                    }else {
                        Guest h = (Guest) currentGame.getNetwork();
                        h.start(ip);
                    }

                    return null;
                }
            };

            // 3️⃣ Quand Game.launch() est terminé → afficher GamePane.fxml
            gameTask.setOnSucceeded(e -> {
                String path2 = System.getProperty("user.dir") + File.separator + App.fxmlDir + File.separator + "GamePane.fxml";
                File fxmlFile2 = new File(path2);
                if (!fxmlFile2.exists()) {
                    System.out.println("Le fichier FXML n'existe pas : " + path);
                    System.exit(-1);
                }
                try {
                    URL fxmlFileUrl = fxmlFile2.toURI().toURL();
                    loader.setLocation(fxmlFileUrl);
                    Parent root = loader.load();

                    GamePane controller = loader.getController();
                    controller.set(this.game);
                    controller.setStage();

                    Scene scene = new Scene(root);
                    stage.setScene(scene);
                    stage.setTitle("Mode Progression");
                    stage.show();
                } catch (Exception ee) {
                    ee.printStackTrace();
                }
            });

            // 4️⃣ Lancer la tâche dans un thread séparé
            new Thread(gameTask).start();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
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
