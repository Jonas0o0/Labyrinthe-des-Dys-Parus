package fr.univlille.iut.s302.dysparus.utils;

import fr.univlille.iut.s302.dysparus.domain.Cell;
import javafx.scene.image.Image;

import javafx.scene.image.ImageView;
import javafx.scene.paint.ImagePattern;

import java.io.File;
import java.util.HashMap;
import java.util.Map;

public class Cells {
    public static int maxCellSize = 625;
    public static int minCellSize = 25;

    public static String filePath= Cells.class.getResource(File.separator+"img").toExternalForm();

    private static final Map<String, Image> imageCache = new HashMap<>();

    public static int cellSize(int width, int height) {
        int max = Integer.max(width, height);
        if (max * minCellSize > maxCellSize) {
            return maxCellSize/max;
        }
        return minCellSize;
    }

    public static ImagePattern playerIcon(int i) {
        if (i == 1) {// player 1
            return new ImagePattern(new Image(Cells.class.getResource(File.separator + "img/test.png").toExternalForm()));
        }else if(i == 2){//player 2
            return new ImagePattern(new Image(Cells.class.getResource(File.separator + "img/test.png").toExternalForm()));
        }
        return null;
    }

    public static ImageView imgView(Cell cell, int size) {
        if((cell == null) || (size <= 0) ){
            return null;
        }
        String img_path = switch (cell.getID()) {
            case 0 ->  // cell Empty
                    filePath +File.separator +"empty.png";
            case 1 ->  // cell Wall
                    filePath + File.separator+"wall.png";
            case 2 ->  // cell Start
                    filePath + File.separator+"start.png";
            case 3 ->  // cell Start2
                    filePath + File.separator+"start.png";
            case 4 ->  // cell End
                    filePath + File.separator+"end.png";
            case 5 ->  // cell Lever
                    filePath + File.separator+"lever.png";
            case 6 ->  // cell LockedDoor
                    filePath + File.separator+"lockedoor.png";
            default -> "";
        };
        if(img_path.isEmpty()){
            return null;
        }

        Image img = imageCache.computeIfAbsent(img_path, Image::new);

        ImageView iv = new ImageView(img);
        iv.setFitWidth(size);
        iv.setFitHeight(size);
        return iv;
    }
}
