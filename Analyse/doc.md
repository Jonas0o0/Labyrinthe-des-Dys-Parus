Le Labyrinthe des DysParus
===

# Équipe et organisation du travail

Les aménagés (4I) : Mano Lemaire, Evan Delepine, Benjamin Hanquart, Jonas Facon

- Benjamin : Réalisation des diagrammes de cas d'utilisations et des diagrammes de classes
- Mano : Réalisation des diagrammes de cas d'utilisations et des fiches descriptives
- Jonas : Réalisation des maquettes hautes fidélités sur Figma
- Evan : Réalisation des maquettes hautes fidélités sur Figma

# Cas d’utilisation

<!-- Inclure le diagramme de cas d’utilisation, par exemple sous forme de -->
<!-- capture d’écran. -->

<!-- Inclure des fiches descriptives et des prototypes d’interface pour ces -->
<!-- fonctionnalités: -->

<!--     Charger profil -->
<!--     Afficher progression -->
<!--     Lancer mode progression -->
<!--     Déplacer joueur -->
	
<!-- Chaque prototype d’interface est constitué d’une suite d’écrans, ou -->
<!-- d’une arborescence d’écrans si plusieurs chemins d’interaction sont -->
<!-- possibles. Les prototypes peuvent être en faible fidélité. Ils peuvent -->
<!-- être dessinés à la main ou générés en utilisant un logiciel. -->

<!-- Des images des prototypes seront inclus dans le rapport (pas de lien -->
<!-- externe). Les images doivent être lisibles et avec une résolution -->
<!-- suffisante pour qu’on puisse zoomer et lire le texte qui s’y trouve. -->

Voici notre diagramme de cas d'utilisation :

![Capture de diagramme d'utilisation](Images/diagramme_utilisation.png)

[Lien vers nos prototypes d'interface](https://www.figma.com/proto/kwxQXSqtpFqXN9b9fdYFxa/Paper-Wireframe-Kit--Community-?node-id=7579-480&t=zaWp66CjFgyRk41b-1)

# Fiches descriptives

## System : Labyrinthe  
### User case : Charger profil  

_Acteur principal_ : Player  
_Précondition_ : Avoir un profil existant  
_Garantie en cas de succès_ : Réussir à charger le profil  
_Garantie minimale_ : Rien ne se passe  
_Scénario nominal_ :  
    1- La joueuse décide de charger un profil  
    2- Le système affiche la liste des profils  
    3- La joueuse indique quel profil elle souhaite  
    4- Le système charge l'état du profil  
	
![charger_profil](Images/charger_profil.png)
	
## System : Labyrinthe
### User case : Déplacer Joueuse
_Acteur Principal_ : Player  
_Acteur Secondaire_ : System  
_Précondition_ : Une partie est lancée  
_Garantie en cas de Succès_ : Déplacement de la joueuse.  
_Garantie en mininal_ : Le joueur reste a l'état initial.  
_Scénario nominal_ :
* **1-** la joueuse actionne ses fléche directionelles.
* **2-** Le System vérifie que la joueuse peut se Déplacer vers la direction choisie et déplace la joueuse .

_Scénario alternatif_ :
* **A1- 2** -> Le System verifie que la joueuse peut se déplacer , la joueuse ne peut pas se déplacer et affiche un message d'erreur, la Joueuse ne se déplace pas.

![déplacer joueuse](Images/deplacer_joueuse.png)

## System : Labyrinthe  
### User case : Afficher progression  

_Acteur principal_ : Player  
_Précondition_ :  
_Garantie en cas de succès_ : Affiche la progression actuelle et accède à un ancien niveau  
_Garantie minimal_ : Affiche la progression et revient au menu principal  
_Scénario nominal_ :
    1- La joueuse décide d'afficher la progression  
    2- Le système affiche la progression du profil actuel  
    3- La joueuse choisit un niveau ou une difficulté antérieure  
    4- Le système lance une partie au niveau et à la difficulté choisis  
_Scénario alternatif_ :  
    A1- 3 -> La joueuse choisit de revenir au menu principal  
    A2- Le système affiche le menu principal  

![afficher progression](Images/afficher_progression.png)

## System : Labyrinthe  
### User case : Lancer mode progression  

_Acteur principal_ : Player  
_Précondition_ : Avoir un profil chargé  
_Garantie en cas de succès_ : Lancer une partie en mode progression dans le dernier niveau disponible pour ce profil  
_Garantie minimal_ : Rien ne se passe  
_Scénario nominal_ :  
    1- La joueuse décide de lancer une partie en mode progression  
    2- Le système affiche les niveaux de difficulté disponibles  
    3- La joueuse choisit son niveau de difficulté  
    4- Le système lance une partie avec difficulté choisie  

![lancer mode progression](Images/lancer_mode_progression.png)

# Diagramme de classes

Voici notre diagramme des classes réalisé grâce à [mermaid](https://github.com/mermaid-js/mermaid) 

```mermaid
classDiagram
    class Player {
        -nickname: String
        -id: int
        -y: int
        -x: int
    }

    class Game {
        +move(Direction)
        +save()
        +load()
    }

    class Maze {
        +finish  boolean
        +isFinish() boolean
        +generateMaze(int)
        +generateMaze(int,int,double)
        +verifyMaze()
        +save()
        +isWall(int, int) boolean
        +isPath(int,int) boolean
        +mark(int,int)
        +isMarked(int,int) boolean
    }

    class Stage{
        +canGoNext() boolean
        +save()
    }

    class Cell {
        <<enumeration>>
        Start
        End
        Wall
        Empty
        Player
    }

    class Difficulty {
        <<enumeration>>
        Easy
        Normal
        Hard
    }

    class Direction {
        <<enumeration>>
        Right
        Left
        Up
        Down
    }
    Game  --> "1" Player : Player
    Game  --> "0...*" Maze : MazeLibre
    Maze --> "0...*" Cell : maze
    Stage --> "3...3" Maze: challenge
    Game --> "0...*" Stage: stages
    Maze --> "1" Difficulty : difficulty
	Player --> "1" Maze : currentMaze
```
