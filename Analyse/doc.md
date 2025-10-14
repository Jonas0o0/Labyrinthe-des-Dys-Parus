Le Labyrinthe des DysParus
===

# Équipe et organisation du travail

Les aménagés (4I) : Mano Lemaire, Evan Delepine, Benjamin Hanquart, Jonas Facon

- Benjamin : Réalisation des diagrammes de cas d'utilisations et des diagrammes de classes
- Mano : Réalisation des diagrammes de cas d'utilisations et des fiches descriptives
- Jonas : Réalisation des maquettes hautes fidélités sur Figma
- Evan : Réalisation des maquettes hautes fidélités sur Figma

# Cas d’utilisation

Inclure le diagramme de cas d’utilisation, par exemple sous forme de
capture d’écran.

Inclure des fiches descriptives et des prototypes d’interface pour ces
fonctionnalités:

    Charger profil
    Afficher progression
    Lancer mode progression
    Déplacer joueur
	
Chaque prototype d’interface est constitué d’une suite d’écrans, ou
d’une arborescence d’écrans si plusieurs chemins d’interaction sont
possibles. Les prototypes peuvent être en faible fidélité. Ils peuvent
être dessinés à la main ou générés en utilisant un logiciel.

Des images des prototypes seront inclus dans le rapport (pas de lien
externe). Les images doivent être lisibles et avec une résolution
suffisante pour qu’on puisse zoomer et lire le texte qui s’y trouve.

[Lien vers nos prototypes d'interface](https://www.figma.com/proto/kwxQXSqtpFqXN9b9fdYFxa/Paper-Wireframe-Kit--Community-?node-id=7579-480&t=zaWp66CjFgyRk41b-1)

# Diagramme de classes

Inclure un diagramme de classes qui permet d’implémenter toutes les
fonctionnalités pour le Jalon 1. Le diagramme sera construit suivant
la méthode vue on analyse. L’image du diagramme doit être de
résolution suffisante permettant de zoomer et lire le texte qui y
figure.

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
        +load(Player)
    }

    class Maze {
        +finish  boolean
        +isFinish() boolean
        +generateMaze(int)
        +generateMaze(int,int,double)
        +verifyMaze()
        +save()
        +isWall() boolean
        +isPath() boolean
        +mark()
        +isMarked() boolean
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
    Player  --> "1" Game : Player
    Game  --> "0...*" Maze : MazeLibre
    Maze --> "0...*" Cell : maze
    Stage --> "3...3" Maze: challenge
    Game --> "0...*" Stage: stages
    Maze --> "1" Difficulty : -difficulty


```