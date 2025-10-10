package tp2;

public class ParcoursLargeur {
    public static void main(String[] args){
        Labyrinthe l = new Labyrinthe();
        File f = new File(); // Utilisation de notre classe File

        f.enfiler(l.entree());
        l.poserMarque(l.entree());

        boolean sortie_trouvee = false;
        Cellule[][] parents = new Cellule[l.n()][l.n()]; // Pour retrouver le chemin

        while(!f.isEmpty()){
            Cellule c = f.defiler();

            if(c.equals(l.sortie())){
                System.out.println("Sortie trouvée (parcours en largeur)");
                sortie_trouvee = true;

                // Reconstruire le chemin en remontant les parents
                Cellule current = c;
                Pile chemin = new Pile();

                while(current != null){
                    chemin.push(current.toArray());
                    int[] coords = current.toArray();
                    current = parents[coords[0]][coords[1]];
                }

                // Marquer le chemin
                while(!chemin.isEmpty()){
                    Cellule cell = chemin.pop();
                    l.poserMarqueChemin(cell.toArray());
                    try {
                        Thread.sleep(10);
                    } catch(InterruptedException e){}
                }

                break;
            } else {
                // Explorer tous les voisins
                int[] coords = c.toArray();
                int x = coords[0];
                int y = coords[1];

                // Vérifier les 4 directions
                int[][] directions = {{1, 0}, {0, 1}, {-1, 0}, {0, -1}};

                for(int[] dir : directions){
                    int nx = x + dir[0];
                    int ny = y + dir[1];

                    if(nx >= 0 && nx < l.n() && ny >= 0 && ny < l.n()
                            && !l.estMur(nx, ny) && !l.estMarque(nx, ny)){

                        int[] voisin = new int[]{nx, ny};
                        f.enfiler(voisin);
                        l.poserMarque(voisin);
                        parents[nx][ny] = c; // Enregistrer le parent
                    }
                }
            }

            // Ralentir l'affichage
            try {
                Thread.sleep(10);
            } catch(InterruptedException e){}
        }

        if(!sortie_trouvee){
            System.out.println("Il n'y a pas de chemin reliant l'entrée à la sortie");
        }
    }
}
