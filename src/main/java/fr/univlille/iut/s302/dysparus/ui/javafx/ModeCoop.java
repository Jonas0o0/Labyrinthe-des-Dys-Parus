package fr.univlille.iut.s302.dysparus.ui.javafx;

import fr.univlille.iut.s302.dysparus.App;
import fr.univlille.iut.s302.dysparus.domain.Coop;
import fr.univlille.iut.s302.dysparus.domain.Game;
import fr.univlille.iut.s302.dysparus.network.Guest;
import fr.univlille.iut.s302.dysparus.network.Host;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.stage.Stage;

import java.io.File;
import java.net.URL;
import java.util.concurrent.CopyOnWriteArrayList;


public class ModeCoop implements View<Game>{

    private  Game game;

    @FXML
    private Spinner<Integer> width, height, wall;

    @FXML
    private ChoiceBox<String> type;

    @Override
    public void set(Game game) {
        this.game = game;
        game.addAboObserver(this);
        this.update(game);
    }



    @Override
    public void update(Game game) {

    }

    @FXML
    public void host(ActionEvent actionEvent) {
        Stage stage = (Stage) ((Node) actionEvent.getSource()).getScene().getWindow();
        this.game.removeAboObserver(this);
        FXMLLoader loader = new FXMLLoader();
        String path = System.getProperty("user.dir") + File.separator + App.fxmlDir + File.separator + "MenuCoop.fxml";
        File fxmlFile = new File(path);
        if (!fxmlFile.exists()) {
            System.out.println("Le fichier FXML n'existe pas : " + path);
            System.exit(-1);
        }
        try {
            URL fxmlFileUrl = fxmlFile.toURI().toURL();
            loader.setLocation(fxmlFileUrl);
            Parent root = loader.load();

            MenuCoop controller = loader.getController();
            controller.set(new Coop(true));

            Scene scene = new Scene(root);
            stage.setScene(scene);
            stage.setTitle("Menu Coop");
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    public void join(ActionEvent actionEvent) {
        Stage stage = (Stage) ((Node) actionEvent.getSource()).getScene().getWindow();
        this.game.removeAboObserver(this);
        FXMLLoader loader = new FXMLLoader();
        String path = System.getProperty("user.dir") + File.separator + App.fxmlDir + File.separator + "MenuCoop.fxml";
        File fxmlFile = new File(path);
        if (!fxmlFile.exists()) {
            System.out.println("Le fichier FXML n'existe pas : " + path);
            System.exit(-1);
        }
        try {
            URL fxmlFileUrl = fxmlFile.toURI().toURL();
            loader.setLocation(fxmlFileUrl);
            Parent root = loader.load();

            MenuCoop controller = loader.getController();
            controller.set(new Coop(false));

            Scene scene = new Scene(root);
            stage.setScene(scene);
            stage.setTitle("Menu Coop");
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    public void goBack(ActionEvent actionEvent) {
        Stage stage = (Stage) ((Node) actionEvent.getSource()).getScene().getWindow();
        this.game.removeAboObserver(this);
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
