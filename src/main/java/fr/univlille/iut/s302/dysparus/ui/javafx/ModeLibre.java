package fr.univlille.iut.s302.dysparus.ui.javafx;

import fr.univlille.iut.s302.dysparus.domain.Game;
import fr.univlille.iut.s302.dysparus.utils.Fxml;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;

public class ModeLibre implements View<Game>{

    @FXML
    private RadioButton omniBtn, localBtn, fogBtn, exploreBtn;

    @FXML
    private ToggleGroup vueToggleGroup;

    private  Game game;

    @FXML
    private Slider width, height, wall;

    @FXML
    Label widthValue, heightValue, wallValue;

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
        omniBtn.setUserData("OmniVue");
        localBtn.setUserData("LocalVue");
        fogBtn.setUserData("FogVue");
        exploreBtn.setUserData("ExploreVue");

        widthValue.setText("Largeur : " + (int) width.getValue());
        width.valueProperty().addListener((obs, oldV, newV) -> {
            widthValue.setText("Largeur : " + newV.intValue());
        });

        heightValue.setText("Longueur : " + (int) height.getValue());
        height.valueProperty().addListener((obs, oldV, newV) -> {
            heightValue.setText("Longueur : " + newV.intValue());
        });

        wallValue.setText("Pourcentage de mur : " + (int) wall.getValue());
        wall.valueProperty().addListener((obs, oldV, newV) -> {
            wallValue.setText("Pourcentage de mur : " + newV.intValue());
        });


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

    public String getVueSelectionnee() {
        return (String) vueToggleGroup.getSelectedToggle().getUserData();
    }

    @Override
    public void update(Game game) {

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

    @FXML
    public void play(ActionEvent actionEvent) {
        this.game.startFreePlay((int)this.width.getValue(), (int)this.height.getValue(), this.wall.getValue() / 100, type.getValue(), this.getVueSelectionnee());
        this.game.setCurrent(this.game.getMazeLibre());
        Stage stage = (Stage) ((Node) actionEvent.getSource()).getScene().getWindow();
        this.game.removeAboObserver(this);
        FXMLLoader loader = new FXMLLoader();
        try {
            Parent gameRoot = Fxml.loadWithLoader("GamePane.fxml", loader);

            GamePane controller = loader.getController();
            controller.set(this.game);

            stage.setScene(new Scene(gameRoot));
            stage.setTitle("Bienvenue");
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
