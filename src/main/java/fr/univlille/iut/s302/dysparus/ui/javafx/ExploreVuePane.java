package fr.univlille.iut.s302.dysparus.ui.javafx;

import fr.univlille.iut.s302.dysparus.domain.Cell;
import fr.univlille.iut.s302.dysparus.domain.Game;
import fr.univlille.iut.s302.dysparus.domain.Maze;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;

import static fr.univlille.iut.s302.dysparus.utils.Cell.cellSize;

public class ExploreVuePane implements View<Game> {

    private Game game;

    @FXML
    private GridPane map;

    @FXML
    private GridPane local;

    @FXML
    private Label info;

    @Override @FXML
    public void update(Game game) {
        this.game = game;
        String win = this.game.getCurrentMaze().isCompleted() ? " Bien joué, tu as gagné ! " : "";
        this.info.setText(this.info.getText().split(" ")[0] + " : " +game.getPlayer().getScore()+ win);
        this.game.getPlayer().markCell();
        map.getChildren().clear();
        int width = game.getPlayer().getCurrentMaze().getWidth();
        int height = game.getPlayer().getCurrentMaze().getHeight();
        Cell[][] mazeGrid = game.getPlayer().getCurrentMaze().getGrid();
        int[] start = game.getPlayer().getCurrentMaze().getStart();
        int[] end = game.getPlayer().getCurrentMaze().getEnd();
        int size = cellSize(width, height);
        int playerX = game.getPlayer().getX();
        int playerY = game.getPlayer().getY();
        Maze maze =  game.getPlayer().getCurrentMaze();
        for (int row = 0; row < height; row++) {
            for (int col = 0; col < width; col++) {
                StackPane cell = new StackPane();
                Cell cellType = mazeGrid[row][col];
                if (maze.isMarked(row, col)) {
                    if (start != null && col == start[1] && row == start[0]) {
                        Rectangle rec = new Rectangle(size, size, Color.BLUE);
                        cell.getChildren().add(rec);
                    } else if (end != null && col == end[1] && row == end[0]) {
                        Rectangle rec = new Rectangle(size, size, Color.RED);
                        cell.getChildren().add(rec);
                    } else {
                        Rectangle rect = new Rectangle(size, size);
                        rect.setFill(cellType == Cell.Wall ? Color.GRAY : Color.WHITE);
                        rect.setStroke(Color.BLACK);
                        cell.getChildren().add(rect);
                    }
                    if ( playerY == col && playerX == row) {
                        Circle cir = new Circle((double) size /2, Color.MAGENTA);
                        cell.getChildren().add(cir);
                    }
                } else {
                    Rectangle rect = new Rectangle(size, size);
                    rect.setFill(Color.BLACK);
                    rect.setStroke(Color.BLACK);
                    cell.getChildren().add(rect);
                }
                map.add(cell, row, col);
            }
        }
        local.getChildren().clear();
        for (int row = -1 ; row <= 1; row++) {
            for (int col = -1 ; col <= 1; col++) {
                StackPane cell = new StackPane();
                Cell cellType = mazeGrid[playerX+row][playerY+col];
                if (start != null && playerX+row == start[0] && playerY+col == start[1]) {
                    Rectangle rec = new Rectangle(size, size, Color.BLUE);
                    cell.getChildren().add(rec);
                } else if (end != null && playerX+row == end[0] && playerY+col == end[1]) {
                    Rectangle rec = new Rectangle(size, size, Color.RED);
                    cell.getChildren().add(rec);
                } else {
                    Rectangle rect = new Rectangle(size, size);
                    rect.setFill(cellType == Cell.Wall ? Color.GRAY : Color.WHITE);
                    rect.setStroke(Color.BLACK);
                    cell.getChildren().add(rect);
                }
                if (0 == col && 0 == row) {
                    Circle cir = new Circle((double) size /2, Color.MAGENTA);
                    cell.getChildren().add(cir);
                }
                local.add(cell, row+1, col+1);
            }
        }
    }


    @Override @FXML
    public void set(Game game){
        this.game = game;
        game.addAboObserver(this);
        update(game);
    }
}
