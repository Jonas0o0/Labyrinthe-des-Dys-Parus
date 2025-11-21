package fr.univlille.iut.s302.dysparus.ui.javafx;

import fr.univlille.iut.s302.dysparus.domain.AbstractModele;
import fr.univlille.iut.s302.dysparus.domain.Direction;
import fr.univlille.iut.s302.dysparus.domain.Game;
import fr.univlille.iut.s302.dysparus.utils.Fxml;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.ScrollPane;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;

public class GamePane implements View<AbstractModele> {

    private AbstractModele game;
    private Object currentViewController;

    @FXML
    private HBox rootHBox;

    @FXML
    private ScrollPane progressionPos;

    @Override
    public void set(AbstractModele game) {
        this.game = game;
        this.game.addAboObserver(this);
        progressionPos.setContent(null);
        progressionPos.setVisible(false);
        progressionPos.setManaged(false);
        this.update(this.game);
    }

    public void setStage(){
        FXMLLoader loader = new FXMLLoader();
        try {
            Parent gameRoot = Fxml.loadWithLoader("ProgressionPane.fxml", loader);

            ProgressionPane controller = loader.getController();
            controller.set((Game) this.game);

            progressionPos.setContent(gameRoot);
            progressionPos.setVisible(true);
            progressionPos.setManaged(true);
        }catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void setVue(String vue) {
        try {
            FXMLLoader loader = new FXMLLoader();
            Parent gameRoot = Fxml.loadWithLoader(vue+"Pane.fxml", loader);

            View controller = loader.getController();
            this.currentViewController = controller;
            controller.set(this.game);

            rootHBox.getChildren().add(gameRoot);
            Platform.runLater(() -> rootHBox.requestFocus());
        }catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void initialize() {
        // Donne le focus au VBox pour recevoir les touches
        Platform.runLater(() -> rootHBox.requestFocus());
    }

    @Override
    public void update(AbstractModele model) {
        String vue = model.getCurrentMaze().getView();
        if(vue.contains("\"")){
            vue =vue.replace("\"", "");
        }

        if (currentViewController != null) {
            String currentVueName = currentViewController.getClass().getSimpleName();

            if (!(vue + "Pane").equals(currentVueName)) {
                if (!rootHBox.getChildren().isEmpty()) {
                    rootHBox.getChildren().removeLast();
                }

                this.setVue(vue);
            }
        } else {
            this.setVue(vue);
        }
    }

    @FXML
    private void handleKeyPressed(KeyEvent event) {
        switch (event.getCode()) {
            case Z:
            case UP:
                this.game.move(Direction.HAUT);
                break;
            case Q:
            case LEFT:
                this.game.move(Direction.GAUCHE);
                break;
            case S:
            case DOWN:
                this.game.move(Direction.BAS);
                break;
            case D:
            case RIGHT:
                this.game.move(Direction.DROITE);
                break;
            case ESCAPE:
                try {
                    this.game.removeAboObserver(this);
                    if(this.game instanceof Game){
                        ((Game)this.game).save();
                    }
                    FXMLLoader loader = new FXMLLoader();
                    Parent gameRoot = Fxml.loadWithLoader("StartPage.fxml", loader);

                    StartPage controller = loader.getController();
                    controller.set(new Game());

                    Stage stage = (Stage) rootHBox.getScene().getWindow();
                    stage.setScene(new Scene(gameRoot));
                    stage.setTitle("Bienvenue");
                    stage.show();
                } catch (Exception e) {
                    e.printStackTrace();
                }
                break;
            default:
                break;
        }
    }

    private void move(Direction direction) {
        boolean completed =  this.game.getPlayer().move(direction, this.game.getCurrentMaze());
        if (completed) {
            this.game.nextMaze();
        }
        this.game.notifyAbobserver();
    }

}
