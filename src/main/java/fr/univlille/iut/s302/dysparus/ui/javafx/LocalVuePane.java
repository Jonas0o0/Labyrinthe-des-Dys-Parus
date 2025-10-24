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
        Cell[][] mazeGrid = game.getPlayer().getCurrentMaze().getGrid();
        int[] start = game.getPlayer().getCurrentMaze().getStart();
        int[] end = game.getPlayer().getCurrentMaze().getEnd();
        int size = 15;
        for (int row = 0; row < height; row++) {
            for (int col = 0; col < width; col++) {
                StackPane cell = new StackPane();
                Cell cellType = mazeGrid[row][col];
                if (end != null && row == end[1] && col == end[0]) {
                    Rectangle rec = new Rectangle(size, size, Color.RED);
                    cell.getChildren().add(rec);
                } else {
                    Rectangle rect = new Rectangle(size, size);
                    rect.setFill(cellType == Cell.Wall ? Color.GRAY : Color.WHITE);
                    rect.setStroke(Color.BLACK);
                    cell.getChildren().add(rect);
                }
                map.add(cell, row, col);
            }
        }
        local.getChildren().clear();
        int playerX = game.getPlayer().getX();
        int playerY = game.getPlayer().getY();
        for (int row = -1 ; row <= 1; row++) {
            for (int col = -1 ; col <= 1; col++) {
                StackPane cell = new StackPane();
                Cell cellType = mazeGrid[playerX+row][playerY+col];
                if (0 == col && 0 == row) {
                    Rectangle rec = new Rectangle(size, size, Color.WHITE);
                    Circle cir = new Circle((double) size /2, Color.MAGENTA);
                    cell.getChildren().addAll(rec,cir);
                } else if (start != null && row == start[1] && col == start[0]) {
                    Rectangle rec = new Rectangle(size, size, Color.BLUE);
                    cell.getChildren().add(rec);
                } else if (end != null && row == end[1] && col == end[0]) {
                    Rectangle rec = new Rectangle(size, size, Color.RED);
                    cell.getChildren().add(rec);
                } else {
                    Rectangle rect = new Rectangle(size, size);
                    rect.setFill(cellType == Cell.Wall ? Color.GRAY : Color.WHITE);
                    rect.setStroke(Color.BLACK);
                    cell.getChildren().add(rect);
                }
                local.add(cell, row+1, col+1);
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
