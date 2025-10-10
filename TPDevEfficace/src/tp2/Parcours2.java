package tp2;

public class Parcours2 {
    public static void main(String[] args){
        Labyrinthe l = new Labyrinthe();
        Pile p = new Pile(); // Utilisation de notre classe Pile

        p.push(l.entree());
        l.poserMarque(l.entree());

        boolean sortie_trouvee = false;

        while(!p.isEmpty()){
            Cellule c = p.peek(); // peek() retourne maintenant une Cellule

            if(c.equals(l.sortie())){
                System.out.println("Sortie trouvée");
                sortie_trouvee = true;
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

            // Ralentir l'affichage
            try {
                Thread.sleep(10);
            } catch(InterruptedException e){}
        }

        if(!sortie_trouvee){
            System.out.println("Il n'y a pas de chemin reliant l'entrée à la sortie");
        } else {
            // Marquer le chemin en rouge
            while(!p.isEmpty()){
                Cellule cell = p.pop();
                l.poserMarqueChemin(cell.toArray());
                try {
                    Thread.sleep(10);
                } catch(InterruptedException e){}
            }
        }
    }
}
