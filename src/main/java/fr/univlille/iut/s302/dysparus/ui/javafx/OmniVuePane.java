package fr.univlille.iut.s302.dysparus.ui.javafx;

import fr.univlille.iut.s302.dysparus.domain.AbstractModele;
import fr.univlille.iut.s302.dysparus.domain.Cell;
import fr.univlille.iut.s302.dysparus.domain.Coop;
import fr.univlille.iut.s302.dysparus.domain.maze.CoopMaze;
import fr.univlille.iut.s302.dysparus.domain.maze.Maze;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.*;

import static fr.univlille.iut.s302.dysparus.utils.Cell.cellSize;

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

                Rectangle rect = new Rectangle(size, size);
                Color fill;
                Integer idx = null;
                if (ct == Cell.LockedDoor || ct == Cell.Lever) {
                    if (maze instanceof CoopMaze) {
                        idx = ((CoopMaze) maze).getCellColor(r, c);
                    }
                }
                switch (ct) {
                    case Wall -> fill = Color.GRAY;
                    case Start -> fill = Color.BLUE;
                    case End -> fill = Color.RED;
                    case Start2 -> fill = Color.GREEN;
                    case LockedDoor -> fill = idx != null ? getElementColor(idx) : Color.BROWN;
                    default -> fill = Color.WHITE;
                }
                rect.setFill(fill);
                rect.setStroke(Color.BLACK);
                cell.getChildren().add(rect);

                if(ct==Cell.End) {
                    Image img = new Image(getClass().getResource("/img/test.png").toExternalForm());
                    ImageView iv = new ImageView(img);
                    iv.setFitWidth(size);
                    iv.setFitHeight(size);
                    cell.getChildren().add(iv);
                }
                if (ct == Cell.Lever) {
                    Color lever = idx != null ? getElementColor(idx) : Color.GOLD;
                    double t = size * 0.6;
                    Polygon tri = new Polygon(0.0, -t / 2, -t / 2, t / 2, t / 2, t / 2);
                    tri.setFill(lever);
                    tri.setStroke(Color.BLACK);
                    tri.setStrokeWidth(1.2);
                    cell.getChildren().add(tri);
                }
                if (pX == r && pY == c) {
                    Circle cir = new Circle(size / 2.0 - 2, Color.GOLD);
                    cir.setStroke(Color.BLACK);
                    cell.getChildren().add(cir);
                }
                if (p2X != null && p2Y != null && p2X == r && p2Y == c && !(pX == r && pY == c)) {
                    Circle cir2 = new Circle(size / 2.0 - 4, Color.GREEN);
                    cir2.setStroke(Color.BLACK);
                    cell.getChildren().add(cir2);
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
