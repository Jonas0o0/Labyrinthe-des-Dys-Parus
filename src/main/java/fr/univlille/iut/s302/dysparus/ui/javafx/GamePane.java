package fr.univlille.iut.s302.dysparus.ui.javafx;

import fr.univlille.iut.s302.dysparus.App;
import fr.univlille.iut.s302.dysparus.domain.Direction;
import fr.univlille.iut.s302.dysparus.domain.Game;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.io.File;
import java.net.URL;

public class GamePane implements View{

    private Game game;
    private Object currentViewController;

    @FXML
    private HBox rootHBox;

    @Override
    public void setGame(Game game) {
        this.game = game;
        this.game.addAboObserver(this);
        this.update(this.game);
    }

    public void setModeProgression() {
        this.setStage();
        this.setVue();
    }

    public void setModeLibre(){
        this.setVue();
    }

    public void setStage(){
        try {
            String path = System.getProperty("user.dir") + File.separator + App.fxmlDir + File.separator + "ProgressionPane.fxml";
            File fxmlFile = new File(path);

            if (!fxmlFile.exists()) {
                System.out.println("Le fichier FXML n'existe pas : " + path);
                System.exit(-1);
            }
            FXMLLoader stageLoader = new FXMLLoader();
            URL fxmlFileUrl = fxmlFile.toURI().toURL();
            stageLoader.setLocation(fxmlFileUrl);

            Parent stagePane = stageLoader.load();

            ProgressionPane controller = stageLoader.getController();
            controller.setGame(this.game);

            rootHBox.getChildren().add(stagePane);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void setVue() {
        FXMLLoader loader = new FXMLLoader();
        String path;
        if (App.vue.equals("OmniVue")) {
            try {
                path = System.getProperty("user.dir") + File.separator + App.fxmlDir + File.separator + "OmniVuePane.fxml";
                File fxmlFile = new File(path);

                if (!fxmlFile.exists()) {
                    System.out.println("Le fichier FXML n'existe pas : " + path);
                    System.exit(-1);
                }
                FXMLLoader omniLoader = new FXMLLoader();
                URL fxmlFileUrl = fxmlFile.toURI().toURL();
                omniLoader.setLocation(fxmlFileUrl);

                Parent omniPane = omniLoader.load();

                OmniVuePane controller = omniLoader.getController();

                this.currentViewController = controller;

                controller.setGame(this.game);

                rootHBox.getChildren().add(omniPane);

            } catch (Exception e) {
                e.printStackTrace();
            }
        }else if (App.vue.equals("FogVue")) {
            try {
                path = System.getProperty("user.dir") + File.separator + App.fxmlDir + File.separator + "FogVuePane.fxml";
                File fxmlFile = new File(path);

                if (!fxmlFile.exists()) {
                    System.out.println("Le fichier FXML n'existe pas : " + path);
                    System.exit(-1);
                }
                FXMLLoader omniLoader = new FXMLLoader();
                URL fxmlFileUrl = fxmlFile.toURI().toURL();
                omniLoader.setLocation(fxmlFileUrl);

                Parent fogPane = omniLoader.load();

                FogVuePane controller = omniLoader.getController();

                this.currentViewController = controller;

                controller.setGame(this.game);

                rootHBox.getChildren().add(fogPane);

            } catch (Exception e) {
                e.printStackTrace();
            }
        }else{
            try {
                path = System.getProperty("user.dir") + File.separator + App.fxmlDir + File.separator + "LocalVuePane.fxml";
                File fxmlFile = new File(path);

                if (!fxmlFile.exists()) {
                    System.out.println("Le fichier FXML n'existe pas : " + path);
                    System.exit(-1);
                }
                FXMLLoader localLoader = new FXMLLoader();
                URL fxmlFileUrl = fxmlFile.toURI().toURL();
                localLoader.setLocation(fxmlFileUrl);

                Parent localPane = localLoader.load();

                LocalVuePane controller = localLoader.getController();

                this.currentViewController = controller;

                controller.setGame(this.game);

                rootHBox.getChildren().add(localPane);

            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    @FXML
    private void initialize() {
        // Donne le focus au VBox pour recevoir les touches
        Platform.runLater(() -> rootHBox.requestFocus());
    }

    @Override
    public void update(Game model) {
        String vue = model.getCurrentMaze().getView();

        if (currentViewController != null) {
            String currentVueName = currentViewController.getClass().getSimpleName();

            if (!(vue + "Pane").equals(currentVueName)) {
                if (!rootHBox.getChildren().isEmpty()) {
                    rootHBox.getChildren().removeLast();
                }

                setVue();
            }
        } else {
            setVue();
        }
    }

    @FXML
    private void handleKeyReleased(KeyEvent event) {
        if (event.getCode().toString().equalsIgnoreCase("Z")) {
            this.game.move(Direction.HAUT);
        }
        if (event.getCode().toString().equalsIgnoreCase("Q")) {
            this.game.move(Direction.GAUCHE);
        }
        if (event.getCode().toString().equalsIgnoreCase("S")) {
            this.game.move(Direction.BAS);
        }
        if (event.getCode().toString().equalsIgnoreCase("D")) {
            this.game.move(Direction.DROITE);
        }
    }

}
