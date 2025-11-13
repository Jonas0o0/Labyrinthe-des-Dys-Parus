package fr.univlille.iut.s302.dysparus.utils;

public class Cell {
    public static int maxCellSize = 625;
    public static int minCellSize = 25;

    public static int cellSize(int width, int height) {
        int max = Integer.max(width, height);
        if (max * minCellSize > maxCellSize) {
            return maxCellSize/max;
        }
        return minCellSize;
    }
}
