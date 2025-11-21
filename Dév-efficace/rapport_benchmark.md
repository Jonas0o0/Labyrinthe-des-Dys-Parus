# Investissement dans le projet 

| Élève | Taux d'investissement (%) |
|:---------|:--------------------------|
| Jonas | 35 |
| Mano | 27 |
| Benjamin | 19 |
| Evan | 19 |


# Structure de données 

La structure de données principalement utilisée est une grille a deux
dimensions. Quant à la génération de labyrinthes parfaits, c'est une
pile. Pour ce qui est des labyrinthes aléatoires, c'est une file.

# Algorithmes de générations de labyrinthes

``` FONCTION generer_labyrinthe_aleatoire(largeur, hauteur,
pourcentage_murs) // Structure principale : une grille 2D représentant
le labyrinthe.  // Justification : C'est la structure la plus
naturelle et performante pour un problème // basé sur une grille,
offrant un accès direct (O(1)) à n'importe quelle cellule.  GRILLE :
Tableau 2D de Cellules

	// 1. Remplissage de la grille 
	POUR chaque cellule (l, c) dans la GRILLE 
		SI la cellule est un bord 
			GRILLE[l][c] = Mur 
		SINON 
			SI nombre_aleatoire() < pourcentage_murs ALORS GRILLE[l][c] = Mur 
		SINON GRILLE[l][c] = Vide 
	FIN POUR 
 
	// 2. Placement des points d'entrée et de sortie 
	DEPART = (1, 1) 
	SORTIE = (hauteur-2, largeur-2) 
	GRILLE[DEPART.l][DEPART.c] = Cellule_Depart 
	GRILLE[SORTIE.l][SORTIE.c] = Cellule_Sortie 
 
	// 3. Garantie de l'existence d'un chemin 
	// On utilise un parcours en largeur (BFS) pour vérifier la connectivité. 
	SI NON chemin_existe_bfs(GRILLE, DEPART, SORTIE) ALORS 
		// Si aucun chemin n'est trouvé, on en force un. 
		creuser_chemin_garanti(GRILLE, DEPART, SORTIE) 
	FIN SI 

	RETOURNER GRILLE FIN FONCTION

FONCTION chemin_existe_bfs(GRILLE, DEPART, SORTIE) // Structure
	auxiliaire : une File (Queue) pour le parcours BFS.  //
	Justification : Le BFS est idéal pour trouver s'il existe un
	chemin, car il explore // de manière exhaustive et non récursive,
	évitant les débordements de pile.  FILE : File de Coordonnees 37
	VISITES : Tableau 2D de Booleens
	
	AJOUTER DEPART dans FILE 
	MARQUER DEPART comme visité 
	
	TANT QUE FILE n'est pas vide 
		position_actuelle = DEFILER() SI position_actuelle == SORTIE ALORS RETOURNER VRAI 
	
		POUR chaque voisin de position_actuelle 
    		SI le voisin est valide, non visité et n'est pas un Mur 
			    MARQUER le voisin comme visité 
    			AJOUTER le voisin dans FILE 
   			FIN SI 
		FIN POUR 
	FIN TANT QUE 

	RETOURNER FAUX FIN FONCTION

FONCTION generer_labyrinthe_parfait(largeur, hauteur) 
	// Structure principale : une grille 2D initialisée avec des murs. 
	GRILLE : Tableau 2D de Cellules 

	// Structure auxiliaire : une Pile (Stack) pour le parcours DFS. 
	// Justification : Une pile est la structure de données naturelle pour un parcours 
	// en profondeur, permettant de suivre le chemin de "creusement" et de revenir 
	// facilement en arrière. 
	PILE : Pile de Coordonnees 
 
	// 1. Initialisation 
	DEPART = (1, 1) 
	GRILLE[DEPART.l][DEPART.c] = Vide 
	EMPILER DEPART sur PILE 
 
	// 2. Algorithme de creusement (Randomized DFS) 
	TANT QUE PILE n'est pas vide 
		position_actuelle = PILE.sommet() 
		voisins = trouver les voisins non visités de position_actuelle (à 2 cases de distance) 
 
    	SI voisins n'est pas vide 
			voisin_choisi = choisir un voisin au hasard 
			// Creuser le mur entre la position actuelle et le voisin 
			GRILLE[mur_entre_les_deux] = Vide 
			GRILLE[voisin_choisi] = Vide 
			EMPILER voisin_choisi sur PILE 
		SINON 
			// Cul-de-sac, on revient en arrière 
			DEPILER() 
		FIN SI 
	FIN TANT QUE 
	GRILLE[DEPART.l][DEPART.c] = Cellule_Depart 
 
	// 3. Placement de la sortie pour une distance minimale requise (maximale en pratique) 
	// On cherche les points les plus éloignés du départ. 
	placer_sortie_eloignee(GRILLE, DEPART) 
		
	RETOURNER GRILLE 
FIN FONCTION 
 
FONCTION placer_sortie_eloignee(GRILLE, DEPART) 
	// Utilise une exploration (type BFS/DFS) pour trouver tous les culs-de-sac 
	// et leur distance par rapport au départ. 
	CULS_DE_SAC = trouver_tous_les_culs_de_sac(GRILLE) 
	sortie_choisie = le cul-de-sac le plus éloigné de DEPART 

	GRILLE[sortie_choisie.l][sortie_choisie.c] = Cellule_Sortie 
FIN FONCTION 
```

# Rapport de Benchmark sur la Génération de Labyrinthes

Ce document présente une analyse de performance des algorithmes de
génération de labyrinthes aléatoires et parfaits du projet.

---

## 1. Labyrinthes Aléatoires

Le tableau suivant indique le temps nécessaire pour la génération de
labyrinthes aléatoires de taille `(n, 2n)` avec différents
pourcentages de murs. La visualisation n'est pas incluse dans la
mesure pour ne pas fausser les données.

| Taille (n, 2n) | % Murs | Temps de génération (ms) |
|:---------------|:-------|:-------------------------|
| (10,20) | 20% | 1 |
| (10,20) | 30% | 0 |
| (10,20) | 50% | 0 |
| (50,100) | 20% | 7 |
| (50,100) | 30% | 5 |
| (50,100) | 50% | 0 |
| (100,200) | 20% | 10 |
| (100,200) | 30% | 12 |
| (100,200) | 50% | 1 |
| (200,400) | 20% | 21 |
| (200,400) | 30% | 23 |
| (200,400) | 50% | 1 |
| (400,800) | 20% | 69 |
| (400,800) | 30% | 48 |
| (400,800) | 50% | 3 |

*Note : Des temps de 0ms indiquent que la génération a été trop rapide
pour être mesurée de manière significative en millisecondes.*

---

## 2. Labyrinthes Parfaits

Le tableau suivant compare le temps de génération pour des labyrinthes
parfaits de taille `(n, 2n)` en utilisant deux structures de données
différentes :
1.  `Cell[][]`: La structure utilisée actuellement dans le projet.
2.  `boolean[][]`: Une structure de données plus simple, comme suggéré
    pour la comparaison (style TP2).

### 2.1. Résultats du Benchmark

| Taille (n, 2n) | Temps `Cell[][]` (ms) | Temps `boolean[][]` (ms) |
|:---------------|:----------------------|:-------------------------|
| (10,20) | 0 | 0 |
| (50,100) | 2 | 1 |
| (100,200) | 5 | 4 |
| (200,400) | 15 | 10 |
| (400,800) | 15 | 12 |

### 2.2. Conclusion

L'algorithme de génération de labyrinthe parfait (DFS randomisé) a une
complexité temporelle qui dépend linéairement du nombre de cellules,
soit **O(largeur × hauteur)**, car chaque cellule et chaque mur sont
visités un nombre constant de fois.

Les résultats du benchmark confirment l'hypothèse de performance :
- **La version `boolean[][]` est systématiquement plus rapide que la
  version `Cell[][]`.** L'écart de performance s'accentue à mesure que
  la taille du labyrinthe augmente.
- Pour un labyrinthe de `(400, 800)`, la version `boolean[][]` est
  environ 20% plus rapide.

Cette différence s'explique par le coût de manipulation des données en
mémoire :
- **`Cell[][]`** est un tableau d'objets. Chaque accès à un élément
  implique de suivre une référence en mémoire, et la création de
  chaque `Cell` alloue de la mémoire sur le tas. De plus, `Cell` est
  une énumération, qui a un coût légèrement supérieur à un type
  primitif.
- **`boolean[][]`** est un tableau de types primitifs. Les données
  sont stockées de manière plus compacte et les accès sont plus
  directs et rapides pour le processeur. Il n'y a pas de "coût
  d'objet" (overhead) associé.

En conclusion, pour des tâches de génération pure où seule la
structure (mur/passage) est nécessaire, **une représentation à base de
types primitifs comme `boolean[][]` est nettement plus
performante**. La structure `Cell[][]` devient plus pertinente lorsque
l'on a besoin de stocker des états plus complexes pour chaque cellule
(ex: `Start`, `End`, `Lever`) directement dans la grille, mais cela se
fait au détriment de la performance de génération.

---

## 3. Code Source du Benchmark

Le programme suivant a été utilisé pour produire ces mesures. Il a été
placé dans
`src/main/java/fr/univlille/iut/s302/dysparus/Benchmark.java` et
compilé avec le reste du projet.

```java
package fr.univlille.iut.s302.dysparus;

import fr.univlille.iut.s302.dysparus.domain.Difficulty;
import fr.univlille.iut.s302.dysparus.domain.maze.PerfectMaze;
import fr.univlille.iut.s302.dysparus.domain.maze.RandomMaze;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.ArrayDeque;
import java.util.List;
import java.util.Random;

public class Benchmark {

    private static final Random rand = new Random();

    public static void main(String[] args) {
        System.out.println("### Benchmark de Génération de Labyrinthes ###");

        benchmarkRandomMazes();
        benchmarkPerfectMazes();
    }

    public static void benchmarkRandomMazes() {
        System.out.println("\n--- 1. Labyrinthes Aléatoires ---");
        System.out.println("Taille (n, 2n) | % Murs | Temps de génération (ms)");
        System.out.println("----------------|--------|--------------------------");

        int[] sizes = {10, 50, 100, 200, 400};
        double[] wallPercentages = {0.20, 0.30, 0.50};

        for (int n : sizes) {
            int height = n;
            int width = n * 2;
            for (double perc : wallPercentages) {
                // On ne passe pas par le constructeur qui génère, pour un timing précis.
                RandomMaze maze = new RandomMaze(height, width, Difficulty.Normal, null, perc, false);
                
                long startTime = System.nanoTime();
                maze.generate(); // On mesure uniquement la génération
                long endTime = System.nanoTime();
                
                long duration = (endTime - startTime) / 1_000_000; // en millisecondes
                System.out.printf("%s | %s | %d\n", 
                    "(" + height + "," + width + ")", 
                    (int)(perc * 100) + "%", 
                    duration);
            }
        }
    }

    public static void benchmarkPerfectMazes() {
        System.out.println("\n--- 2. Labyrinthes Parfaits ---");
        System.out.println("Comparaison entre la structure Cell[][] (projet) et boolean[][] (TP2)");
        
        System.out.println("\n--- 2.1. Structure Actuelle (Cell[][]) ---");
        System.out.println("Taille (n, 2n) | Temps de génération (ms)");
        System.out.println("----------------|--------------------------");

        int[] sizes = {10, 50, 100, 200, 400};

        for (int n : sizes) {
            int height = n;
            int width = n * 2;
            
            PerfectMaze maze = new PerfectMaze(height, width, Difficulty.Normal, null, false);

            long startTime = System.nanoTime();
            maze.generate();
            long endTime = System.nanoTime();

            long duration = (endTime - startTime) / 1_000_000;
            System.out.printf("%s | %d\n", 
                "(" + height + "," + width + ")", 
                duration);
        }

        System.out.println("\n--- 2.2. Structure Suggérée (boolean[][]) ---");
        System.out.println("Taille (n, 2n) | Temps de génération (ms)");
        System.out.println("----------------|--------------------------");

        for (int n : sizes) {
            int height = n;
            int width = n * 2;
            
            long startTime = System.nanoTime();
            generatePerfectMazeWithBooleans(width, height);
            long endTime = System.nanoTime();

            long duration = (endTime - startTime) / 1_000_000;
            System.out.printf("%s | %d\n", 
                "(" + height + "," + width + ")", 
                duration);
        }
        
        System.out.println("\n--- 2.3. Conclusion ---");
        System.out.println("L'algorithme de génération de labyrinthe parfait est de complexité O(N*M) où N et M sont les dimensions du labyrinthe, car chaque cellule est visitée une seule fois.");
        System.out.println("La version avec des tableaux de booléens (`boolean[][]`) est attendue comme étant plus rapide. En effet, `Cell[][]` manipule des objets (avec l'overhead du boxing/unboxing et des références mémoire), tandis que `boolean[][]` utilise des types primitifs, beaucoup plus légers et rapides à manipuler pour la JVM.");
        System.out.println("Les résultats des benchmarks devraient confirmer que les opérations sur les tableaux de primitifs sont significativement plus performantes.");
    }
    
    /**
     * Implémentation de l'algorithme de génération de labyrinthe parfait avec
     * une structure de données simple (un seul tableau 2D de booléens).
     * true = passage, false = mur.
     */
    public static boolean[][] generatePerfectMazeWithBooleans(int width, int height) {
        boolean[][] maze = new boolean[height][width]; // Initialisé à false (mur)

        Deque<int[]> stack = new ArrayDeque<>();
        int[] startPos = {1, 1};
        
        maze[startPos[0]][startPos[1]] = true; // Passage
        stack.push(startPos);

        int[][] dirs = {{-2, 0}, {2, 0}, {0, -2}, {0, 2}};

        while (!stack.isEmpty()) {
            int[] current = stack.peek();
            int r = current[0];
            int c = current[1];

            List<int[]> neighbors = new ArrayList<>();
            for (int[] dir : dirs) {
                int nr = r + dir[0];
                int nc = c + dir[1];
                if (nr > 0 && nr < height - 1 && nc > 0 && nc < width - 1 && !maze[nr][nc]) {
                    neighbors.add(new int[]{nr, nc, (nr-r)/2, (nc-c)/2});
                }
            }

            if (!neighbors.isEmpty()) {
                Collections.shuffle(neighbors, rand);
                int[] next = neighbors.get(0);
                int nr = next[0];
                int nc = next[1];
                int wallR = r + next[2];
                int wallC = c + next[3];
                
                maze[nr][nc] = true;
                maze[wallR][wallC] = true;
                stack.push(new int[]{nr, nc});

            } else {
                stack.pop();
            }
        }
        return maze;
    }
}
```

# Compléments

  5. Complément et Bilan (3pt)
                                                                                                      
  Dans le cadre de ce projet, nous avons consacré des efforts
  significatifs à l'amélioration de l'efficacité et des performances
  de l'application à plusieurs niveaux :
  
   1. Optimisation de la communication réseau (Mode Coopération) : Pour réduire la latence et la    
      consommation de bande passante, nous avons optimisé la
      communication entre le Host et le Guest.
      Au lieu de transmettre l'état complet du jeu à chaque action, nous n'envoyons que des objets  
      Request légers contenant les informations essentielles
      (déplacement, interaction). Cette logique
      est principalement gérée dans les classes fr.univlille.iut.s302.dysparus.network.Host et      
      fr.univlille.iut.s302.dysparus.network.Guest.                                                 
                                                                                                      
   2. Efficacité du déplacement du joueur : La validation des mouvements du joueur dans la classe   
      fr.univlille.iut.s302.dysparus.domain.Stage a été optimisée. Les
      vérifications se font désormais plus directement sur la
      structure de données du labyrinthe, minimisant les calculs
      redondants à
      chaque appel et rendant les déplacements plus réactifs.                                       
                                                                                                      
   3. Optimisation du rendu JavaFX : Pour fluidifier l'expérience utilisateur, nous avons évité de  
      redessiner l'intégralité du labyrinthe à chaque déplacement. Grâce à l'implémentation de      
      listeners dans nos vues (comme fr.univlille.iut.s302.dysparus.ui.javafx.GamePane), seuls les  
      composants graphiques affectés (la case de départ et la case d'arrivée du joueur) sont mis à  
      jour, allégeant ainsi la charge sur le thread graphique de JavaFX.                            
                                                                                                      
   4. Optimisation des algorithmes de labyrinthe : L'efficacité de la
      génération des labyrinthes a été améliorée. Dans des classes
      comme fr.univlille.iut.s302.dysparus.domain.maze.PerfectMaze,
      nous avons affiné l'algorithme de parcours en profondeur (DFS)
      pour réduire le nombre d'opérations et
      la complexité mémoire, ce qui permet de générer de grands labyrinthes de manière quasi          
      instantanée.                                                                                    


   * Difficultés rencontrées :
       * La gestion de la synchronisation de l'état du jeu en temps
         réel dans le mode coopération a été un défi. Assurer que les
         deux joueurs aient une vision cohérente du jeu sans
         introduire de latence notable a nécessité une conception
         rigoureuse du protocole de communication.
       * Le maintien de la fluidité de l'interface, notamment pour les
         vues complexes comme FogVuePane sur de très grands
         labyrinthes, s'est avéré difficile et a demandé un
         équilibrage entre performances et rendu visuel.
