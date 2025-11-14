package fr.univlille.iut.s302.dysparus.ui.javafx;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.fxml.FXML;
import javafx.scene.layout.StackPane;
import javafx.scene.text.Text;
import javafx.util.Duration;

public class LoadingPane{

    @FXML
    private Text loadingText;

    private String baseText = "EN ATTENTE DE CONNEXION";
    private int dotCount = 0;

    public void initialize() {

        Timeline timeline = new Timeline(
                new KeyFrame(Duration.seconds(0.5), event -> {
                    dotCount = (dotCount + 1) % 4; // 0,1,2,3 → boucle
                    loadingText.setText(baseText + ".".repeat(dotCount));
                })
        );

        timeline.setCycleCount(Timeline.INDEFINITE);
        timeline.play();
    }
}