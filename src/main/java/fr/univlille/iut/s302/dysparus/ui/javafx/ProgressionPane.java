package fr.univlille.iut.s302.dysparus.ui.javafx;

import fr.univlille.iut.s302.dysparus.domain.Game;
import fr.univlille.iut.s302.dysparus.domain.Stage;
import fr.univlille.iut.s302.dysparus.utils.Fxml;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.layout.VBox;

import java.util.ArrayList;

public class ProgressionPane implements View<Game> {

    private Game game;

    @FXML
    private VBox rootVBox;

    public void set(Game game) {
        this.game = game;
        this.game.addAboObserver(this);
        this.update(this.game);
    }

    public void update(Game game) {
        this.game = game;
        Node first = rootVBox.getChildren().isEmpty() ? null : rootVBox.getChildren().get(0);
        rootVBox.getChildren().clear();
        if (first != null) {
            rootVBox.getChildren().add(first);
        }
        ArrayList<Stage> stages = game.getStage();
        for (int i  = 0; i < stages.size(); i++) {
            if (i != 0){
                if (stages.get(i-1).canGoNext()){
                    addStage(i);
                }
            }else {
                addStage(i);
            }
        }
    }

    public void addStage(int nStage){
        FXMLLoader loader = new FXMLLoader();
        try {
            Parent gameRoot = Fxml.loadWithLoader("StagePane.fxml", loader);

            StagePane controller = loader.getController();
            controller.setNStage(nStage);
            controller.set(this.game);

            rootVBox.getChildren().add(gameRoot);
        }catch (Exception e) {
            e.printStackTrace();
        }
    }
}
