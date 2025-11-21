package fr.univlille.iut.s302.dysparus.ui.javafx;

import fr.univlille.iut.s302.dysparus.domain.AbstractModele;
import fr.univlille.iut.s302.dysparus.domain.Cell;
import fr.univlille.iut.s302.dysparus.domain.maze.Maze;
import fr.univlille.iut.s302.dysparus.utils.Cells;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.*;

import static fr.univlille.iut.s302.dysparus.utils.Cells.cellSize;
import static fr.univlille.iut.s302.dysparus.utils.Cells.imgView;

public class LocalVuePane implements View<AbstractModele> {

    private AbstractModele game;

    @FXML
    private GridPane map;

    @FXML
    private GridPane local;

    @FXML
    private Label info;

    @Override @FXML
    public void update(AbstractModele game) {
        this.game = game;
        String win = this.game.getCurrentMaze().isCompleted() ? " Bien joué, tu as gagné ! " : "";
        this.info.setText(this.info.getText().split(" ")[0] + " : " +game.getScore()+ win);
        map.getChildren().clear();
        Maze maze =  game.getCurrentMaze();
        int width = maze.getWidth();
        int height = maze.getHeight();
        Cell[][] mazeGrid = maze.getGrid();
        int[] start = maze.getStart();
        int[] end = maze.getEnd();
        int size = cellSize(width, height);
        for (int row = 0; row < height-1; row++) {
            for (int col = 0; col < width-1; col++) {
                StackPane cell = new StackPane();
                Cell cellType = mazeGrid[row][col];
                if (end != null && row == end[0] && col == end[1]) {
                    cell.getChildren().add(imgView(Cell.End,size));
                } else if(cellType==Cell.Empty) {

                cell.getChildren().add(imgView(Cell.Empty,size));
            }else if(cellType==Cell.Wall) {
                cell.getChildren().add(imgView(Cell.Wall,size));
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
                if (start != null && playerX+row == start[0] && playerY+col == start[1]) {
                    cell.getChildren().add(imgView(Cell.Start,size));
                } else if (end != null && playerX+row == end[0] && playerY+col == end[1]) {
                    cell.getChildren().add(imgView(Cell.End,size));
                } else if(cellType==Cell.Empty) {

                    cell.getChildren().add(imgView(Cell.Empty,size));
                }else if(cellType==Cell.Wall) {
                    cell.getChildren().add(imgView(Cell.Wall,size));
                }
                if (0 == col && 0 == row) {
                    Circle cir = new Circle((double) Cells.minCellSize/2, Color.MAGENTA);
                    cell.getChildren().add(cir);
                }
                local.add(cell, row+1, col+1);
            }
        }
    }


    @Override @FXML
    public void set(AbstractModele game){
        this.game = game;
        game.addAboObserver(this);
        update(game);
    }
}
