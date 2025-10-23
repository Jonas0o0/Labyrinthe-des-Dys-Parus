package fr.univlille.iut.s302.dysparus.ui.javafx;

import fr.univlille.iut.s302.dysparus.domain.Cell;
import fr.univlille.iut.s302.dysparus.domain.Game;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.*;

public class LocalVuePane implements View {

    private Game game;

    @FXML
    private GridPane map;

    @FXML
    private GridPane local;

    @Override @FXML
    public void update(Game game) {
        this.game = game;
        map.getChildren().clear();
        int width = game.getPlayer().getCurrentMaze().getWidth();
        int height = game.getPlayer().getCurrentMaze().getHeight();
        for (int row = 0; row < height; row++) {
            for (int col = 0; col < width; col++) {
                StackPane cell = new StackPane();
                if(game.getPlayer().getCurrentMaze().getStart().equals(Cell.Start)){
                    Circle cir = new Circle(50, Color.BLUE);
                    cell.getChildren().add(cir);
                }else if(game.getPlayer().getCurrentMaze().getEnd().equals(Cell.End)){
                    Circle cir = new Circle(50, Color.RED);
                    cell.getChildren().add(cir);
                }else{
                    Rectangle rect = new Rectangle(50, 50);
                    cell.getChildren().add(rect);
                }
                map.add(cell, col, row);
            }
        }
        local.getChildren().clear();
        for (int row = game.getPlayer().getY()-1; row < game.getPlayer().getY()+2; row++) {
            for (int col = game.getPlayer().getX()-1; col < game.getPlayer().getX()+2; col++) {
                StackPane cell = new StackPane();
                if(game.getPlayer().getX() == col && game.getPlayer().getY() == row) {
                    Polygon pol = new Polygon(25, 0, 0, 50, 50, 50);
                    cell.getChildren().add(pol);
                }else if(game.getPlayer().getCurrentMaze().getStart().equals(Cell.Start)){
                    Circle cir = new Circle(50, Color.BLUE);
                    cell.getChildren().add(cir);
                }else if(game.getPlayer().getCurrentMaze().getEnd().equals(Cell.End)){
                    Circle cir = new Circle(50, Color.RED);
                    cell.getChildren().add(cir);
                }else{
                    Rectangle rect = new Rectangle(50, 50);
                    cell.getChildren().add(rect);
                }
                local.add(cell, col, row);
            }
        }
    }

    @Override @FXML
    public void setGame(Game game){
        this.game = game;
        game.addAboObserver(this);
        update(game);
    }
}
