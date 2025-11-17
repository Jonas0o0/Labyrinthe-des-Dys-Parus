package fr.univlille.iut.s302.dysparus.ui.javafx;

import fr.univlille.iut.s302.dysparus.domain.Coop;
import fr.univlille.iut.s302.dysparus.domain.Game;
import fr.univlille.iut.s302.dysparus.utils.Fxml;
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

    @FXML
    private void initialize() {
        if (width != null) {
            width.setValueFactory(
                    new SpinnerValueFactory.IntegerSpinnerValueFactory(15, 50, 20)
            );
            width.setEditable(false);
        }
        if (height != null) {
            height.setValueFactory(
                    new SpinnerValueFactory.IntegerSpinnerValueFactory(15, 50, 20)
            );
            height.setEditable(false);
        }
        if (wall != null) {
            wall.setDisable(true);
        }
        if (type != null) {
            type.getItems().addAll("Coopératif");
            type.setValue("Coopératif");
            type.setDisable(true);
        }
    }

    @Override
    public void update(Game game) {

    }

    @FXML
    public void host(ActionEvent actionEvent) {
        int mazeWidth = (width != null && width.getValue() != null) ? width.getValue() : 20;
        int mazeHeight = (height != null && height.getValue() != null) ? height.getValue() : 20;
        Stage stage = (Stage) ((Node) actionEvent.getSource()).getScene().getWindow();
        this.game.removeAboObserver(this);
        FXMLLoader loader = new FXMLLoader();
        try {
            Coop coopGame = new Coop(true);
            coopGame.startCoop(mazeWidth, mazeHeight);
            Parent gameRoot = Fxml.loadWithLoader("MenuCoop.fxml", loader);
            MenuCoop controller = loader.getController();
            controller.set(coopGame);
            stage.setScene(new Scene(gameRoot));
            stage.setTitle("Menu Coop - Host");
            stage.show();
        }catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    public void join(ActionEvent actionEvent) {
        int mazeWidth = (width != null && width.getValue() != null) ? width.getValue() : 20;
        int mazeHeight = (height != null && height.getValue() != null) ? height.getValue() : 20;
        Stage stage = (Stage) ((Node) actionEvent.getSource()).getScene().getWindow();
        this.game.removeAboObserver(this);
        FXMLLoader loader = new FXMLLoader();
        try {
            Coop coopGame = new Coop(false);
            coopGame.startCoop(mazeWidth, mazeHeight);
            Parent gameRoot = Fxml.loadWithLoader("MenuCoop.fxml", loader);
            MenuCoop controller = loader.getController();
            controller.set(coopGame);
            stage.setScene(new Scene(gameRoot));
            stage.setTitle("Menu Coop - Join");
            stage.show();
        }catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    public void goBack(ActionEvent actionEvent) {
        Stage stage = (Stage) ((Node) actionEvent.getSource()).getScene().getWindow();
        this.game.removeAboObserver(this);
        FXMLLoader loader = new FXMLLoader();
        try {
            Parent gameRoot = Fxml.loadWithLoader("StartPage.fxml", loader);

            StartPage controller = loader.getController();
            controller.set(this.game);

            stage.setScene(new Scene(gameRoot));
            stage.setTitle("Bienvenue");
            stage.show();
        }catch (Exception e) {
            e.printStackTrace();
        }
    }

}
