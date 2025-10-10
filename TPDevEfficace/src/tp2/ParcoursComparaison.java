package tp2;

public class ParcoursComparaison {

    // Parcours en profondeur avec Pile
    public static void parcoursEnProfondeur() {
        System.out.println("=== PARCOURS EN PROFONDEUR (Pile) ===");
        Labyrinthe l = new Labyrinthe();
        Pile p = new Pile();

        p.push(l.entree());
        l.poserMarque(l.entree());

        boolean sortie_trouvee = false;
        int nb_cases_explorees = 0;

        while(!p.isEmpty()){
            Cellule c = p.peek();
            nb_cases_explorees++;

            if(c.equals(l.sortie())){
                System.out.println("Sortie trouvée !");
                System.out.println("Nombre de cases explorées : " + nb_cases_explorees);
                System.out.println("Longueur du chemin : " + p.size());
                sortie_trouvee = true;

                // Marquer le chemin
                while(!p.isEmpty()){
                    Cellule cell = p.pop();
                    l.poserMarqueChemin(cell.toArray());
                }
                break;
            } else {
                int[] tmp = l.voisin(c.toArray());
                if(tmp != null){
                    p.push(tmp);
                    l.poserMarque(tmp);
                } else {
                    p.pop();
                }
            }
        }

        if(!sortie_trouvee){
            System.out.println("Pas de chemin trouvé");
        }
    }

    // Parcours en largeur avec File
    public static void parcoursEnLargeur() {
        System.out.println("\n=== PARCOURS EN LARGEUR (File) ===");
        Labyrinthe l = new Labyrinthe();
        File f = new File();

        f.enfiler(l.entree());
        l.poserMarque(l.entree());

        boolean sortie_trouvee = false;
        int nb_cases_explorees = 0;
        Cellule[][] parents = new Cellule[l.n()][l.n()];

        while(!f.isEmpty()){
            Cellule c = f.defiler();
            nb_cases_explorees++;

            if(c.equals(l.sortie())){
                System.out.println("Sortie trouvée !");
                System.out.println("Nombre de cases explorées : " + nb_cases_explorees);

                // Compter la longueur du chemin
                Cellule current = c;
                int longueur = 0;
                Pile chemin = new Pile();

                while(current != null){
                    chemin.push(current.toArray());
                    longueur++;
                    int[] coords = current.toArray();
                    current = parents[coords[0]][coords[1]];
                }

                System.out.println("Longueur du chemin : " + longueur);
                sortie_trouvee = true;

                // Marquer le chemin
                while(!chemin.isEmpty()){
                    Cellule cell = chemin.pop();
                    l.poserMarqueChemin(cell.toArray());
                }
                break;
            } else {
                int[] coords = c.toArray();
                int x = coords[0];
                int y = coords[1];

                int[][] directions = {{1, 0}, {0, 1}, {-1, 0}, {0, -1}};

                for(int[] dir : directions){
                    int nx = x + dir[0];
                    int ny = y + dir[1];

                    if(nx >= 0 && nx < l.n() && ny >= 0 && ny < l.n()
                            && !l.estMur(nx, ny) && !l.estMarque(nx, ny)){

                        int[] voisin = new int[]{nx, ny};
                        f.enfiler(voisin);
                        l.poserMarque(voisin);
                        parents[nx][ny] = c;
                    }
                }
            }
        }

        if(!sortie_trouvee){
            System.out.println("Pas de chemin trouvé");
        }
    }

    public static void main(String[] args) {
        // Décommenter celui que vous voulez tester

        parcoursEnProfondeur();

        // Attendre un peu avant le second parcours
        try {
            Thread.sleep(2000);
        } catch(InterruptedException e){}

        // parcoursEnLargeur();
    }
}
