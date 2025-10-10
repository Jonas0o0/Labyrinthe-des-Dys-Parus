package tp2;

public class Pile {
    private Cellule[] elements;
    private int sommet;
    private static final int CAPACITE_INITIALE = 100;

    // Constructeur
    public Pile() {
        this.elements = new Cellule[CAPACITE_INITIALE];
        this.sommet = -1;
    }

    // Constructeur avec capacité personnalisée
    public Pile(int capacite) {
        this.elements = new Cellule[capacite];
        this.sommet = -1;
    }

    // Empiler un élément
    public void push(Cellule c) {
        if (sommet >= elements.length - 1) {
            agrandir();
        }
        sommet++;
        elements[sommet] = c;
    }

    // Surcharge pour accepter int[]
    public void push(int[] coords) {
        push(new Cellule(coords));
    }

    // Dépiler un élément
    public Cellule pop() {
        if (isEmpty()) {
            throw new RuntimeException("Pile vide");
        }
        Cellule element = elements[sommet];
        elements[sommet] = null; // Libérer la référence
        sommet--;
        return element;
    }

    // Consulter le sommet sans dépiler
    public Cellule peek() {
        if (isEmpty()) {
            throw new RuntimeException("Pile vide");
        }
        return elements[sommet];
    }

    // Vérifier si la pile est vide
    public boolean isEmpty() {
        return sommet == -1;
    }

    // Obtenir la taille de la pile
    public int size() {
        return sommet + 1;
    }

    // Agrandir le tableau si nécessaire
    private void agrandir() {
        Cellule[] nouveauTableau = new Cellule[elements.length * 2];
        for (int i = 0; i <= sommet; i++) {
            nouveauTableau[i] = elements[i];
        }
        elements = nouveauTableau;
    }

    // Afficher la pile (utile pour le débogage)
    @Override
    public String toString() {
        if (isEmpty()) {
            return "Pile vide";
        }
        StringBuilder sb = new StringBuilder("Pile [");
        for (int i = 0; i <= sommet; i++) {
            int[] coords = elements[i].toArray();
            sb.append("(").append(coords[0]).append(",").append(coords[1]).append(")");
            if (i < sommet) {
                sb.append(", ");
            }
        }
        sb.append("]");
        return sb.toString();
    }
}
