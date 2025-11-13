package fr.univlille.iut.s302.dysparus.ui.javafx;

import fr.univlille.iut.s302.dysparus.domain.Game;

import fr.univlille.iut.s302.dysparus.domain.Cell;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.*;

import static fr.univlille.iut.s302.dysparus.utils.Cell.cellSize;

public class FogVuePane implements View<Game> {

    private Game game;

    @FXML
    private GridPane map;

    @FXML
    private Label info;

    @Override @FXML
    public void update(Game game) {
        this.game = game;
        String win = this.game.getCurrentMaze().isCompleted() ? " Bien joué, tu as gagné ! " : "";
        this.info.setText(this.info.getText().split(" ")[0] + " : " +game.getPlayer().getScore()+ win);
        map.getChildren().clear();
        int width = game.getPlayer().getCurrentMaze().getWidth();
        int height = game.getPlayer().getCurrentMaze().getHeight();
        Cell[][] mazeGrid = game.getPlayer().getCurrentMaze().getGrid();
        int[] start = game.getPlayer().getCurrentMaze().getStart();
        int[] end = game.getPlayer().getCurrentMaze().getEnd();
        int size = cellSize(width, height);
        int pX = this.game.getPlayer().getX();
        int pY = this.game.getPlayer().getY();
        int visibleDistance = 3;
        for (int row = 0; row < height; row++) {
            for (int col = 0; col < width; col++) {
                StackPane cell = new StackPane();
                Cell cellType = mazeGrid[row][col];

                boolean visible = Math.abs(row - pX) <= visibleDistance && Math.abs(col - pY) <= visibleDistance;

                if (visible) {
                    if (start != null && row == start[1] && col == start[0]) {
                        Rectangle rec = new Rectangle(size, size, Color.BLUE);
                        rec.setStroke(Color.BLACK);
                        cell.getChildren().add(rec);
                    } else if (end != null && row == end[0] && col == end[1]) {
                        Rectangle rec = new Rectangle(size, size, Color.RED);
                        rec.setStroke(Color.BLACK);
                        cell.getChildren().add(rec);
                    } else {
                        Rectangle rect = new Rectangle(size, size);
                        rect.setFill(cellType == Cell.Wall ? Color.GRAY : Color.WHITE);
                        rect.setStroke(Color.BLACK);
                        cell.getChildren().add(rect);
                    }
                } else {
                    Rectangle rect = new Rectangle(size, size);
                    rect.setFill(Color.BLACK);
                    rect.setStroke(Color.BLACK);
                    cell.getChildren().add(rect);
                }

                // dessiner le joueur toujours (au-dessus)
                if (pX == row && pY == col) {
                    Circle cir = new Circle((double) size / 2 - 3, Color.MAGENTA);
                    cir.setStroke(Color.BLACK);
                    cir.setStrokeWidth(1);
                    cell.getChildren().add(cir);
                }


                map.add(cell, row, col);
            }
        }
    }

    @Override
    public void set(Game game){
        this.game = game;
        game.addAboObserver(this);
        update(game);
    }
}

