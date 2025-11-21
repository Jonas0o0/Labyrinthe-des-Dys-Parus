package fr.univlille.iut.s302.dysparus.ui.javafx;

import fr.univlille.iut.s302.dysparus.domain.Game;
import fr.univlille.iut.s302.dysparus.domain.Player;
import fr.univlille.iut.s302.dysparus.utils.Fxml;
import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.value.ObservableValue;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.input.MouseEvent;
import javafx.stage.Stage;
import javafx.scene.Node;

public class StartPage implements View<Game>{

    private Game game;

    @FXML
    private TextField pseudo;

    @FXML
    private TableView<String> savesTable;

    @FXML
    private TableColumn<String, String> savesColumn;

    @FXML
    private Button newGame;

    @FXML
    private Label pseudoError;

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

//    @FXML
//    public void play(ActionEvent actionEvent) {
//        String pseudoValide = "^[a-zA-Z0-9_]{3,15}$";
//        String pseudo = this.pseudo.getText();
//        if (pseudo.matches(pseudoValide)){
//            this.game.setPlayer(new Player(pseudo));
//            this.game.removeAboObserver(this);
//            Stage stage = (Stage) ((Node) actionEvent.getSource()).getScene().getWindow();
//            FXMLLoader loader = new FXMLLoader();
//            try {
//                Parent gameRoot = Fxml.loadWithLoader("ModeProgression.fxml", loader);
//
//                ModeProgression controller = loader.getController();
//                controller.set(this.game);
//
//                stage.setScene(new Scene(gameRoot));
//                stage.setTitle("Mode Progression");
//                stage.show();
//            }catch (Exception e) {
//                e.printStackTrace();
//            }
//        } else {
//            AlertPopup.show("Pseudo invalide","Votre pseudo doit contenir entre 3 et 15 caractères et ne peut contenir que des lettres et des chiffres");
//        }
//    }

    @FXML
    public void initialize() {
        newGame.setDisable(true);
        newGame.setVisible(false);
        newGame.setManaged(false);
        savesTable.setDisable(true);
        savesTable.setVisible(false);
        savesTable.setManaged(false);
        pseudoError.setVisible(false);
        pseudoError.setManaged(false);

        pseudo.textProperty().addListener(this::handlePseudoChange);

        savesColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue()));

        // Personnalisation des lignes
        savesTable.setRowFactory(tv -> {
            TableRow<String> row = new TableRow<>();

            // Change l'apparence et le comportement de la ligne
            row.itemProperty().addListener((obs, oldItem, newItem) -> {
                if (newItem != null && newItem.equals("Pas de saves")) {
                    row.setDisable(true);            // rend la ligne non interactive
                    row.setStyle("-fx-opacity: 0.5;"); // effet visuel (grisé)
                } else {
                    row.setDisable(false);
                    row.setStyle(""); // reset le style
                }
            });

            // Gère le double-clic seulement si la ligne n’est pas désactivée
            row.setOnMouseClicked(event -> {
                if (!row.isEmpty() && !row.isDisabled() && event.getClickCount() == 2) {
                    String selectedSave = row.getItem();
                    onSaveClicked(selectedSave, event);
                }
            });

            return row;
        });
    }

    private void handlePseudoChange(ObservableValue<? extends String> obs, String oldValue, String newValue) {
        //System.out.println("Pseudo modifié : " + newValue);
        String pseudoValide = "^[a-zA-Z0-9_]{3,15}$";
        if (newValue.matches(pseudoValide)){
            newGame.setDisable(false);
            newGame.setVisible(true);
            newGame.setManaged(true);
            savesTable.setDisable(false);
            savesTable.setVisible(true);
            savesTable.setManaged(true);
            pseudoError.setVisible(false);
            pseudoError.setManaged(false);

            Player player = new Player(newValue);

            this.game.setPlayer(player);
            savesTable.getItems().clear();
            int nbSaves = game.load(game.getPlayer().getNickname());
            if(nbSaves == 0){
                savesTable.getItems().add("Pas de saves");
            }else {
                for (int i = 1; i <= nbSaves; i++) {
                    savesTable.getItems().add("Save " + i);
                }
            }

        }else{
            pseudoError.setText("Pseudo invalide : 3–15 caractères, lettres, chiffres ou _");
            pseudoError.setVisible(true);
            pseudoError.setManaged(true);
            newGame.setDisable(true);
            savesTable.setDisable(true);
        }
    }

    private void onSaveClicked(String saveName, MouseEvent event) {
        this.game = Game.load(this.game.getPlayer().getNickname(), String.valueOf(Integer.parseInt(saveName.split(" ")[1])-1));
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        this.launchGame(stage);
    }

    @FXML
    public void startNewGame(ActionEvent actionEvent) {
        int nbGames = 0;
        if (this.game != null && this.game.getPlayer() != null) {
            nbGames = this.game.load(this.game.getPlayer().getNickname());
        }
        this.game.startModeProgression(nbGames);
        Stage stage = (Stage) ((Node) actionEvent.getSource()).getScene().getWindow();
        this.launchGame(stage);
    }

    void launchGame(Stage stage) {
        if (this.game != null) {
            this.game.removeAboObserver(this);
        }
        FXMLLoader loader = new FXMLLoader();
        try {
            Parent gameRoot = Fxml.loadWithLoader("GamePane.fxml", loader);

            GamePane controller = loader.getController();
            controller.set(this.game);
            controller.setStage();

            stage.setScene(new Scene(gameRoot));
            stage.setTitle("Mode Progression");
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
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
