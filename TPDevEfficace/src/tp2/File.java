package tp2;

public class File {
    private Cellule[] elements;
    private int debut;
    private int fin;
    private int taille;
    private static final int CAPACITE_INITIALE = 100;

    // Constructeur
    public File() {
        this.elements = new Cellule[CAPACITE_INITIALE];
        this.debut = 0;
        this.fin = 0;
        this.taille = 0;
    }

    // Constructeur avec capacité personnalisée
    public File(int capacite) {
        this.elements = new Cellule[capacite];
        this.debut = 0;
        this.fin = 0;
        this.taille = 0;
    }

    // Enfiler un élément (ajouter à la fin)
    public void enfiler(Cellule c) {
        if (taille >= elements.length) {
            agrandir();
        }
        elements[fin] = c;
        fin = (fin + 1) % elements.length; // Circulaire
        taille++;
    }

    // Surcharge pour accepter int[]
    public void enfiler(int[] coords) {
        enfiler(new Cellule(coords));
    }

    // Défiler un élément (retirer du début)
    public Cellule defiler() {
        if (isEmpty()) {
            throw new RuntimeException("File vide");
        }
        Cellule element = elements[debut];
        elements[debut] = null; // Libérer la référence
        debut = (debut + 1) % elements.length; // Circulaire
        taille--;
        return element;
    }

    // Consulter le premier élément sans le retirer
    public Cellule premier() {
        if (isEmpty()) {
            throw new RuntimeException("File vide");
        }
        return elements[debut];
    }

    // Vérifier si la file est vide
    public boolean isEmpty() {
        return taille == 0;
    }

    // Obtenir la taille de la file
    public int size() {
        return taille;
    }

    // Agrandir le tableau si nécessaire
    private void agrandir() {
        Cellule[] nouveauTableau = new Cellule[elements.length * 2];

        // Recopier les éléments dans l'ordre
        for (int i = 0; i < taille; i++) {
            nouveauTableau[i] = elements[(debut + i) % elements.length];
        }

        elements = nouveauTableau;
        debut = 0;
        fin = taille;
    }

    // Afficher la file (utile pour le débogage)
    @Override
    public String toString() {
        if (isEmpty()) {
            return "File vide";
        }
        StringBuilder sb = new StringBuilder("File [");
        for (int i = 0; i < taille; i++) {
            int index = (debut + i) % elements.length;
            int[] coords = elements[index].toArray();
            sb.append("(").append(coords[0]).append(",").append(coords[1]).append(")");
            if (i < taille - 1) {
                sb.append(", ");
            }
        }
        sb.append("]");
        return sb.toString();
    }
}
