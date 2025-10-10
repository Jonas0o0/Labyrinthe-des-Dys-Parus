package tp2;

public class TestFile {
    public static void main(String[] args) {
        File f = new File();

        System.out.println("File vide ? " + f.isEmpty()); // true

        // Enfiler des cellules
        f.enfiler(new Cellule(1, 1));
        f.enfiler(new Cellule(2, 1));
        f.enfiler(new Cellule(3, 1));

        System.out.println("Taille : " + f.size()); // 3
        System.out.println(f); // Affiche la file

        // Consulter le premier
        Cellule premier = f.premier();
        System.out.println("Premier : " + premier); // (1,1)
        System.out.println("Taille après premier : " + f.size()); // 3

        // Défiler
        Cellule c1 = f.defiler();
        System.out.println("Défilé : " + c1); // (1,1)
        System.out.println("Taille après defiler : " + f.size()); // 2

        System.out.println(f); // Affiche la file restante

        // Enfiler plus d'éléments
        f.enfiler(new Cellule(4, 1));
        f.enfiler(new Cellule(5, 1));
        System.out.println(f);

        // Vider la file
        while (!f.isEmpty()) {
            System.out.println("Défile : " + f.defiler());
        }

        System.out.println("File vide ? " + f.isEmpty()); // true

        // Test avec int[]
        f.enfiler(new int[]{7, 7});
        System.out.println("Après enfiler avec int[] : " + f);

        // Test d'agrandissement automatique
        System.out.println("\n=== Test agrandissement ===");
        File petiteFile = new File(3);
        for(int i = 0; i < 10; i++){
            petiteFile.enfiler(new Cellule(i, i));
            System.out.println("Enfilé (" + i + "," + i + "), taille = " + petiteFile.size());
        }
    }
}
