package tp2;

import java.util.HashMap;
import java.util.LinkedList;
import java.util.Queue;

public class ParcoursFile {
    public static void main(String[] args){
        Labyrinthe l = new Labyrinthe();
        Queue<int[]> file = new LinkedList<>();
        HashMap<String, int[]> predecesseur = new HashMap<>();

        file.add(l.entree());
        l.poserMarque(l.entree());
        predecesseur.put(coordToString(l.entree()), null);

        boolean sortie_trouvee = false;
        int[] celluleSortie = null;

        while(!file.isEmpty()){
            int[] celluleCourante = file.poll();

            if(l.estSortie(celluleCourante)){
                System.out.println("Sortie trouvée");
                sortie_trouvee = true;
                celluleSortie = celluleCourante;
                break;
            }

            // Explorer tous les voisins
            int x = celluleCourante[0];
            int y = celluleCourante[1];

            // Directions: droite, bas, haut, gauche
            int[][] directions = {{1, 0}, {0, 1}, {-1, 0}, {0, -1}};

            for(int[] dir : directions){
                int nx = x + dir[0];
                int ny = y + dir[1];

                if(nx >= 0 && nx < l.n() && ny >= 0 && ny < l.n()
                        && !l.estMur(nx, ny) && !l.estMarque(nx, ny)){
                    int[] voisin = new int[]{nx, ny};
                    file.add(voisin);
                    l.poserMarque(voisin);
                    predecesseur.put(coordToString(voisin), celluleCourante);
                }
            }

            try {
                Thread.sleep(2);
            } catch(InterruptedException e){}
        }

        if(!sortie_trouvee){
            System.out.println("Il n'y a pas de chemin reliant l'entrée à la sortie");
        } else {
            // Reconstruire le chemin de la sortie vers l'entrée
            LinkedList<int[]> chemin = new LinkedList<>();
            int[] current = celluleSortie;

            while(current != null){
                chemin.addFirst(current);
                current = predecesseur.get(coordToString(current));
            }

            // Afficher le chemin
            for(int[] cell : chemin){
                l.poserMarqueChemin(cell);
                try {
                    Thread.sleep(10);
                } catch(InterruptedException e){}
            }
        }
    }

    // Méthode utilitaire pour convertir des coordonnées en String (clé HashMap)
    private static String coordToString(int[] coord){
        return coord[0] + "," + coord[1];
    }
}
