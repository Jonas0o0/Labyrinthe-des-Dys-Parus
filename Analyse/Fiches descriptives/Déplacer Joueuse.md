# System : Labyrinthe
## User case : Déplacer Joueuse
_Acteur Principal_ : Player  
_Acteur Secondaire_ : System  
_Précondition_ : Une partie est lancée  
_garantie en cas de Succès_ : Déplacement de la joueuse.  
_Garantie en mininal_ : Le joueur reste a l'état initial.  
_Scénario nominal_ :
* **1-** la joueuse actionne ses fléche directionelles.
* **2-** Le System vérifie que la joueuse peut se Déplacer vers la direction choisie et déplace la joueuse .

_Scénario alternatif_ :
* **A1- 2** -> Le System verifie que la joueuse peut se déplacer , la joueuse ne peut pas se déplacer et affiche un message d'erreur, la Joueuse ne se déplace pas.