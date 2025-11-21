package fr.univlille.iut.s302.dysparus.ui.javafx;

import fr.univlille.iut.s302.dysparus.domain.AbstractModele;
import fr.univlille.iut.s302.dysparus.domain.Cell;
import fr.univlille.iut.s302.dysparus.domain.Coop;
import fr.univlille.iut.s302.dysparus.domain.maze.CoopMaze;
import fr.univlille.iut.s302.dysparus.domain.maze.Maze;
import fr.univlille.iut.s302.dysparus.utils.Cells;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.*;

import static fr.univlille.iut.s302.dysparus.utils.Cells.cellSize;

public class OmniVuePane implements View<AbstractModele>{

    private AbstractModele game;

    @FXML
    private GridPane map;

    @FXML
    private Label info;

    private Color getElementColor(int i) {
        return switch (i) {
            case 0 -> Color.GOLD;
            case 1 -> Color.CRIMSON;
            case 2 -> Color.DODGERBLUE;
            case 3 -> Color.LIMEGREEN;
            default -> Color.PURPLE;
        };
    }

    @Override
    public void update(AbstractModele game) {
        this.game = game;
        String win = this.game.getCurrentMaze().isCompleted() ? " Bien joué, tu as gagné ! " : "";
        this.info.setText(this.info.getText().split(" ")[0] + " : " + game.getScore() + win);
        map.getChildren().clear();
        Maze maze = game.getCurrentMaze();
        int w = maze.getWidth();
        int h = maze.getHeight();
        Cell[][] g = maze.getGrid();
        int size = cellSize(w, h);

        int pX = this.game.getPlayer().getX();
        int pY = this.game.getPlayer().getY();

        Integer p2X = null, p2Y = null;
        if (game instanceof Coop coop && coop.getPlayers().length > 1) {
            int other = coop.isHost() ? 1 : 0;
            p2X = coop.getPlayers()[other].getX();
            p2Y = coop.getPlayers()[other].getY();
        }
        for (int r = 0; r < h; r++) {
            for (int c = 0; c < w; c++) {
                StackPane cell = new StackPane();
                Cell ct = g[r][c];

                cell.getChildren().add(ct == Cell.Wall ? Cells.imgView(ct,size) : Cells.imgView(Cell.Empty,size));

                if (ct != Cell.Wall && ct != Cell.Empty){
                        cell.getChildren().add(Cells.imgView(ct, size));
                }
                if (r == pX && c == pY) {
                    Circle cir = new Circle((double) size / 2 - 3, Color.MAGENTA);
                    cir.setStroke(Color.BLACK);
                    cir.setStrokeWidth(1);
                    cell.getChildren().add(cir);
                }
                if (p2X!=null && p2Y!=null && r == p2X && c == p2Y) {
                    Circle cir = new Circle((double) size / 2 - 3, Color.GREEN);
                    cir.setStroke(Color.BLACK);
                    cir.setStrokeWidth(1);
                    cell.getChildren().add(cir);
                }


                map.add(cell, r, c);
            }
        }
    }

    @Override
    public void set(AbstractModele game) {
        this.game = game;
        game.addAboObserver(this);
        update(game);
    }
}
