package fr.univlille.iut.s302.dysparus.utils;

import fr.univlille.iut.s302.dysparus.domain.maze.CoopMaze;
import fr.univlille.iut.s302.dysparus.domain.maze.Maze;
import fr.univlille.iut.s302.dysparus.domain.maze.MazeFactory;
import fr.univlille.iut.s302.dysparus.domain.Player;

/**
 * Classe utilitaire pour formater et analyser les requêtes réseau.
 * Fournit des méthodes statiques pour convertir les objets du jeu (Joueur, Labyrinthe, etc.)
 * en une représentation sous forme de chaîne de caractères, et vice-versa.
 * Le format utilise un en-tête numérique pour identifier le type de données.
 */
public class Request {
    /**
     * Convertit un booléen en chaîne de requête.
     * En-tête: '0'. Format: "0:1" pour true, "0:0" pour false.
     * @param load Le booléen à convertir.
     * @return La chaîne de requête formatée.
     */
    public static String toString(boolean load){
        return "0:"+ (load ? "1" : "0");
    }

    /**
     * Convertit un objet Player en chaîne de requête.
     * En-tête: '2'. Format: "2:numéroJoueur:x:y".
     * @param p Le joueur à convertir.
     * @param player Le numéro du joueur (0 ou 1).
     * @return La chaîne de requête formatée.
     */
    public static String toString(Player p, int player) {
        return "2:"+player+":"+p.getX() + ":" + p.getY();
    }

    /**
     * Convertit un objet Maze en chaîne de requête.
     * En-tête: '1'. Le reste de la chaîne est la version sérialisée du labyrinthe.
     * @param m Le labyrinthe à convertir.
     * @return La chaîne de requête formatée.
     */
    public static String toString(Maze m){
        if (m instanceof CoopMaze) {
            return "1:"+((CoopMaze) m).saveCoop();
        }
        return "1:"+m.save();
    }

    /**
     * Désérialise une chaîne de requête pour reconstruire un labyrinthe.
     * @param s La chaîne de requête (sans l'en-tête).
     * @return Un nouvel objet {@link Maze}.
     */
    public static Maze toRealMaze(String s){
        return MazeFactory.load(s.substring(2,s.length()));
    }

    /**
     * Désérialise une chaîne de requête pour extraire la position d'un joueur.
     * @param s La chaîne de requête.
     * @return Un tableau d'entiers [x, y, numéroJoueur].
     */
    public static int[] toRealPos(String s){
        int[] res=new int[3];
        String[] parts=s.split(":");
        res[0]=Integer.parseInt(parts[2]);
        res[1]=Integer.parseInt(parts[3]);
        res[2]=Integer.parseInt(parts[1]);
        return res;
    }

    /**
     * Désérialise une chaîne de requête pour extraire un booléen.
     * @param s La chaîne de requête.
     * @return Le booléen désérialisé.
     */
    public static boolean toRealBool(String s){
        String[] parts=s.split(":");
        return parts[1].equals("1");
    }
}
