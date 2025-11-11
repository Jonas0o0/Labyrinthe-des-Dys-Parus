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
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.input.MouseEvent;
import javafx.stage.Stage;

import java.io.File;
import java.net.URL;

public class ModeProgression implements View{

    private Game game;

    @FXML
    private TextField pseudo;

    @FXML
    private TableView<String> savesTable;

    @FXML
    private TableColumn<String, String> savesColumn;

    @Override
    public void setGame(Game game) {
        this.game = game;
        this.game.addAboObserver(this);
        this.update(game);
    }

    @FXML
    public void initialize() {
        savesColumn.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue()));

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


    @Override
    public void update(Game game) {
        this.pseudo.setText(game.getPlayer().getNickname());
        savesTable.getItems().clear();
        int nbSaves = game.load(game.getPlayer().getNickname());
        if(nbSaves == 0){
            savesTable.getItems().add("Pas de saves");
        }else {
            for (int i = 1; i <= nbSaves; i++) {
                savesTable.getItems().add("Save " + i);
            }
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
            controller.setModeProgression();

            Scene scene = new Scene(root);
            stage.setScene(scene);
            stage.setTitle("Mode Progression");
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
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
}
