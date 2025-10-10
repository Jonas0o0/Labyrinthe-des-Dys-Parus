package tp2;

import java.util.Stack;

public class ParcoursPile {
    public static void main(String[] args){
        Labyrinthe l = new Labyrinthe();
        Stack<int[]> p = new Stack<>();
        p.push(l.entree());
        l.poserMarque(l.entree());

        boolean sortie_trouvee = false;

        while(!p.isEmpty()){
            Cellule c = new Cellule(p.peek());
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
            try {
                Thread.sleep(2);
            } catch(InterruptedException e){}
        }
        if(!sortie_trouvee){
            System.out.println("Il n'y a pas de chemin reliant l'entrée à la sortie");
        } else {
            while(!p.isEmpty()){
                int[] cell = p.pop();
                l.poserMarqueChemin(cell);
                try {
                    Thread.sleep(10);
                } catch(InterruptedException e){}
            }
        }
    }
}
