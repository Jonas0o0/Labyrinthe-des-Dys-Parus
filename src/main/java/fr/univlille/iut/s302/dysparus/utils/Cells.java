package fr.univlille.iut.s302.dysparus.utils;

import fr.univlille.iut.s302.dysparus.domain.Cell;
import javafx.scene.image.Image;

import javafx.scene.image.ImageView;

import java.io.File;
import java.util.HashMap;
import java.util.Map;

/**
 * Classe utilitaire pour la gestion de l'affichage des cellules et des joueurs.
 * Fournit des méthodes pour calculer la taille des cellules et pour obtenir les icônes
 * correspondantes sous forme d'objets {@link ImageView}.
 * Inclut un mécanisme de cache pour les images afin d'optimiser les performances.
 */
public class Cells {
    /** Taille maximale en pixels de la grille de jeu. */
    public static int maxCellSize = 625;
    /** Taille minimale en pixels d'une cellule. */
    public static int minCellSize = 25;

    /** Chemin vers le répertoire des images. */
    public static String filePath= Cells.class.getResource(File.separator+"img").toExternalForm();

    private static final Map<String, Image> imageCache = new HashMap<>();

    /**
     * Calcule la taille optimale d'une cellule pour qu'elle s'adapte à l'écran.
     * @param width Le nombre de cellules en largeur.
     * @param height Le nombre de cellules en hauteur.
     * @return La taille calculée en pixels pour une cellule.
     */
    public static int cellSize(int width, int height) {
        int max = Integer.max(width, height);
        if (max * minCellSize > maxCellSize) {
            return maxCellSize/max;
        }
        return minCellSize;
    }

    /**
     * Crée et retourne une icône pour un joueur.
     * @param player Le numéro du joueur (0 ou 1).
     * @param size La taille de l'icône.
     * @return Un {@link ImageView} représentant le joueur.
     */
    public static ImageView playerIcon(int player,int size) {
        String img_path = switch (player) {
            case 0 ->  // player1
                    filePath +File.separator +"player1.png";
            case 1 ->  // player2
                    filePath + File.separator+"player2.png";
            default -> "";
        };
        Image img = imageCache.computeIfAbsent(img_path, Image::new);

        ImageView iv = new ImageView(img);
        iv.setFitWidth(size);
        iv.setFitHeight(size);
        return iv;
    }

    /**
     * Crée et retourne une icône pour un type de cellule donné.
     * @param cell Le type de cellule (ex: Mur, Vide, etc.).
     * @param size La taille de l'icône.
     * @return Un {@link ImageView} représentant la cellule, ou null si le type est invalide.
     */
    public static ImageView cellIcon(Cell cell, int size) {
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
