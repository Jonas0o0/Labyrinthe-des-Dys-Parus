package fr.univlille.iut.s302.dysparus.ui.javafx;

import fr.univlille.iut.s302.dysparus.App;
import fr.univlille.iut.s302.dysparus.domain.Game;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;
import javafx.stage.Stage;

import java.io.File;
import java.net.URL;
import java.util.function.UnaryOperator;


public class ModeLibre implements View{

    private  Game game;

    @FXML
    private TextField width, height, wall;

    @Override
    public void setGame(Game game) {
        this.game = game;
        game.addAboObserver(this);
        this.update(game);
    }

    @FXML
    private void initialize() {
        int maxLength = 3;
        UnaryOperator<TextFormatter.Change> filterInt = change -> {
            String newText = change.getControlNewText();
            if (newText.matches("\\d*(\\.\\d*)?")&& newText.length() <= maxLength) {
                return change;
            }
            return null;
        };
        width.setTextFormatter(new TextFormatter<>(filterInt));
        height.setTextFormatter(new TextFormatter<>(filterInt));
        wall.setTextFormatter(new TextFormatter<>(filterInt));
    }

    @Override
    public void update(Game game) {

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
            controller.setGame(this.game);

            Scene scene = new Scene(root);
            stage.setScene(scene);
            stage.setTitle("Bienvenue");
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    public void play(ActionEvent actionEvent) {
        this.game.startFreePlay(Integer.parseInt(this.width.getText()), Integer.parseInt(this.height.getText()), Double.parseDouble(this.wall.getText()));

        Stage stage = (Stage) ((Node) actionEvent.getSource()).getScene().getWindow();
        this.game.removeAboObserver(this);
        FXMLLoader loader = new FXMLLoader();
        String path = System.getProperty("user.dir") + File.separator + App.fxmlDir + File.separator + "GamePane.fxml";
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
            controller.setModeLibre();

            Scene scene = new Scene(root);
            stage.setScene(scene);
            stage.setTitle("Jeu Libre");
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
