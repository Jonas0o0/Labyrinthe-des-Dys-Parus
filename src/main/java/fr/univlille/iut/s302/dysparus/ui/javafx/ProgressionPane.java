package fr.univlille.iut.s302.dysparus.ui.javafx;

import fr.univlille.iut.s302.dysparus.App;
import fr.univlille.iut.s302.dysparus.domain.Game;
import fr.univlille.iut.s302.dysparus.domain.Stage;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.layout.VBox;

import java.io.File;
import java.net.URL;
import java.util.ArrayList;

public class ProgressionPane implements View {

    private Game game;

    @FXML
    private VBox rootVBox;

    public void setGame(Game game) {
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
        try {
            String path = System.getProperty("user.dir") + File.separator + App.fxmlDir + File.separator + "StagePane.fxml";
            File fxmlFile = new File(path);

            if (!fxmlFile.exists()) {
                System.out.println("Le fichier FXML n'existe pas : " + path);
                System.exit(-1);
            }
            FXMLLoader stageLoader = new FXMLLoader();
            URL fxmlFileUrl = fxmlFile.toURI().toURL();
            stageLoader.setLocation(fxmlFileUrl);

            Parent stagePane = stageLoader.load();

            StagePane controller = stageLoader.getController();
            controller.setNStage(nStage);
            controller.setGame(this.game);

            rootVBox.getChildren().add(stagePane);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
