package fr.univlille.iut.s302.dysparus.ui.javafx;

import fr.univlille.iut.s302.dysparus.App;
import fr.univlille.iut.s302.dysparus.domain.Game;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.control.TextFormatter;
import javafx.stage.Stage;

import java.io.File;
import java.net.URL;
import java.util.function.UnaryOperator;


public class ModeLibre implements View{

    private  Game game;

    @FXML
    private Spinner<Integer> width, height, wall;

    @FXML
    private ChoiceBox<String> type;

    @Override
    public void setGame(Game game) {
        this.game = game;
        game.addAboObserver(this);
        this.update(game);
    }

    @FXML
    private void initialize() {
        width.setValueFactory(
                new SpinnerValueFactory.IntegerSpinnerValueFactory(5, 150, 1)
        );
        height.setValueFactory(
                new SpinnerValueFactory.IntegerSpinnerValueFactory(5, 150, 1)
        );
        wall.setValueFactory(
                new SpinnerValueFactory.IntegerSpinnerValueFactory(0, 100, 1)
        );

        width.setEditable(false);
        height.setEditable(false);
        wall.setEditable(false);

        type.getItems().addAll("Aléatoire", "Parfait");
        type.setValue("Aléatoire"); // valeur par défaut

        type.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if ("Parfait".equals(newVal)) {
                wall.setDisable(true);
            } else {
                wall.setDisable(false);
            }
        });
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
        this.game.startFreePlay(this.width.getValue(),this.height.getValue(),this.wall.getValue().doubleValue()/100, type.getValue());
        this.game.setCurrentMaze(this.game.getMazeLibre());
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
