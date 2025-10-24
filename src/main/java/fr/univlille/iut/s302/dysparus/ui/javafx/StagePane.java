package fr.univlille.iut.s302.dysparus.ui.javafx;

import fr.univlille.iut.s302.dysparus.domain.Game;
import fr.univlille.iut.s302.dysparus.domain.Maze;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.input.MouseEvent;

public class StagePane implements View{

    @FXML
    private Label stage;

    @FXML
    private StackPane esay, medium, hard;

    private Game game;
    private int nStage;

    public void setGame(Game game) {
        this.game = game;
        this.game.addAboObserver(this);
        this.update(this.game);
    }

    public void setNStage(int nStage) {
        this.nStage = nStage;
    }

    public void update(Game game) {
        this.game = game;
        String[] label = this.stage.getText().split(" ");
        this.stage.setText(label[0]+" "+this.nStage+" : ");
        Maze current = game.getCurrentMaze();
        StackPane[] difficult = new StackPane[]{this.esay, this.medium, this.hard};
        for(int i=0; i<difficult.length; i++){
            if(difficult[i] == null){
                difficult[i] = new StackPane();
            }
        }
        for (int i = 0; i < 3; i++) {
            Maze maze = game.getStage().get(this.nStage).getChallenge()[i];
<<<<<<< HEAD
            if (!difficult[i].getChildren().isEmpty()) {
=======
            if(!difficult[i].getChildren().isEmpty()){
>>>>>>> refs/remotes/origin/master
                Node info = difficult[i].getChildren().get(difficult[i].getChildren().size() - 1);
                Node circle = difficult[i].getChildren().get(0);

                if (maze.isFinish()) {
                    if (info instanceof TextField textField) {
                        textField.setText("✓");
                    }
<<<<<<< HEAD
                } else {
=======
                }else {
>>>>>>> refs/remotes/origin/master
                    if (info instanceof TextField textField) {
                        textField.setText("+");
                    }
                }

                if (maze.equals(current)) {
                    if (circle instanceof Circle circle1) {
                        circle1.setFill(Color.BLUE);
                    }
<<<<<<< HEAD
                } else {
=======
                }else {
>>>>>>> refs/remotes/origin/master
                    if (circle instanceof Circle circle1) {
                        circle1.setFill(Color.BLACK);
                    }
                }
            }
        }
    }

    @FXML
    private void handleDifficultyClick(MouseEvent event) {
        StackPane source = (StackPane) event.getSource();
        int difficulty = Integer.parseInt((String) source.getUserData());
        Maze maze = game.getStage().get(this.nStage).getChallenge()[difficulty];
        if (!maze.equals(this.game.getCurrentMaze())) {
            this.game.setCurrent(maze);
        }
    }
}
