package fr.univlille.iut.s302.dysparus.domain;

import fr.univlille.iut.s302.dysparus.domain.maze.CoopMaze;
import fr.univlille.iut.s302.dysparus.domain.maze.Maze;
import fr.univlille.iut.s302.dysparus.domain.maze.MazeFactory;
import fr.univlille.iut.s302.dysparus.network.Guest;
import fr.univlille.iut.s302.dysparus.network.Host;
import fr.univlille.iut.s302.dysparus.network.Network;
import fr.univlille.iut.s302.dysparus.utils.Request;

/**
 * Gère la logique du mode de jeu coopératif.
 * Cette classe orchestre la partie pour deux joueurs, en synchronisant leurs états
 * et leurs actions à travers le réseau. Elle agit comme un modèle pour les vues
 * et s'appuie sur une instance de {@link Network} (soit {@link Host} ou {@link Guest})
 * pour la communication.
 */
public class Coop extends AbstractModele<Coop> {
    Player[] players;
    Maze currentMaze;
    boolean host;
    private Network network;
    private int score;
    private boolean load;
    private boolean player1Finished;
    private boolean player2Finished;

    public boolean isPlayer1Finished() {
        return player1Finished;
    }

    public void setPlayer1Finished(boolean player1Finished) {
        this.player1Finished = player1Finished;
    }

    public boolean isPlayer2Finished() {
        return player2Finished;
    }

    public void setPlayer2Finished(boolean player2Finished) {
        this.player2Finished = player2Finished;
    }

    /**
     * Construit une instance du mode coopératif.
     * @param host true si cette instance est l'hôte de la partie, false si c'est l'invité.
     */
    public Coop(boolean host) {
        this.players = new Player[2];
        this.host = host;
        this.score = 0;
        this.load = false;
        this.player1Finished = false;
        this.player2Finished = false;
        if (host) {
            this.network = new Host(this);
        }else {
            this.network = new Guest(this);
        }
        this.setPlayers(new Player[]{new Player("bili"), new Player("bop")});
    }

    public Network getNetwork(){
        return this.network;
    }

    public boolean getLoad(){
        return this.load;
    }

    public void setLoad(boolean load){
        this.load = load;
    }

    public int getScore() {
        return score;
    }

    public void setHost(boolean host) {
        this.host = host;
    }

    public boolean isHost() {
        return host;
    }

    public void setPlayers(Player[] player) {
        this.players = player;
    }

    public void setPlayer(Player player, int n) {
        this.players[n] = player;
    }

    public Player[] getPlayers() {
        return players;
    }

    public Player getPlayer(int n) {
        return players[n];
    }

    public Player getPlayer() {
        return players[this.host ? 0 : 1];
    }

    @Override
    protected Coop getThis() {
        return this;
    }

    @Override
    public void setCurrent(Maze maze) {
        this.currentMaze = maze;
        this.player1Finished = false;
        this.player2Finished = false;
    }

    @Override
    public Maze getCurrentMaze() {
        return currentMaze;
    }

    /**
     * Gère le déplacement du joueur local.
     * La nouvelle position est validée, puis envoyée à l'autre joueur via le réseau.
     * Gère également la logique de fin de labyrinthe pour chaque joueur.
     * @param direction La direction du déplacement.
     */
    @Override
    public void move(Direction direction) {
        Player currentPlayer;
        if (host) {
            currentPlayer = this.players[0];
        } else {
            currentPlayer = this.players[1];
        }
        int[] currentPlayerCell = new int[]{currentPlayer.getX(), currentPlayer.getY()};
        int[] orientation = new int[]{
                currentPlayerCell[0] + direction.getDir()[0],
                currentPlayerCell[1] + direction.getDir()[1]
        };

        CoopMaze current = (CoopMaze) this.getCurrentMaze();
        int[] end = current.getEnd();
        if (orientation[0] >= 0 && orientation[0] < current.getHeight()
                && orientation[1] >= 0 && orientation[1] < current.getWidth()) {
            if (!current.isCompleted()) {
                if (!current.isWall(orientation[0], orientation[1])) {
                    currentPlayer.setX(orientation[0]);
                    currentPlayer.setY(orientation[1]);
                    this.network.envoyer(Request.toString(currentPlayer, this.host ? 0 : 1));
                    currentPlayer.setScore(currentPlayer.getScore() + 1);
                    System.out.println(end);
                        if (current.isWall(orientation[0], orientation[1])) {
                        current.activateLever(orientation[0], orientation[1]);
                    }
                    if (currentPlayer.getX() == end[0] && currentPlayer.getY() == end[1]) {
                        if (host) {
                            this.player1Finished = true;
                            this.network.envoyer("3:"); // p1_finished
                            if (this.player1Finished && this.player2Finished) {
                                nextMaze();
                            }
                        } else {
                            this.player2Finished = true;
                            this.network.envoyer("4:"); // p2_finished
                        }
                    }
                    if (current.getCell(currentPlayer.getX(), currentPlayer.getY()) == Cell.Lever) {
                        current.activateLever(currentPlayer.getX(), currentPlayer.getY());
                        this.network.envoyer(Request.toString(current));
                    }

                }
            }
            this.notifyAbobserver();
        }
    }

    /**
     * Met à jour la position du joueur distant.
     * @param i Les coordonnées [x, y] du joueur.
     */
    public void refreshPosition(int[] i) {
        int n;
        if (host) {
            n = 1;
        } else {
            n = 0;
        }
        this.players[n].setX(i[0]);
        this.players[n].setY(i[1]);
    }

    /**
     * Notifie les observateurs (vues) d'un changement et envoie l'état
     * du joueur local et du labyrinthe sur le réseau.
     */
    @Override
    public void notifyAbobserver() {
        Player currentPlayer = this.players[this.host ? 0 : 1];
        if (this.currentMaze.getCell(currentPlayer.getX(), currentPlayer.getY()) == Cell.Lever) {
            this.network.envoyer(Request.toString(this.currentMaze));
        }
        this.network.envoyer(Request.toString(this.players[this.host ? 0 : 1], this.host ? 0 : 1));
        super.notifyAbobserver();
    }

    /**
     * Notifie les observateurs (vues) d'un changement d'état,
     * généralement après avoir reçu une mise à jour du réseau.
     */
    public void notifyUI() {
        super.notifyAbobserver();
    }

    /**
     * Passe au labyrinthe suivant.
     * Uniquement l'hôte peut initier cette action. Il génère un nouveau labyrinthe,
     * repositionne les joueurs et envoie le nouvel état à l'invité.
     */
    public void nextMaze() {
        if (host) {
            CoopMaze maze = (CoopMaze) MazeFactory.createMaze("coop", this.currentMaze.getWidth(), this.currentMaze.getHeight(), Difficulty.Normal, "OmniVue", 0);
            this.setCurrent(maze); // This will reset the flags

            // Set player positions for host
            int[] pos1 = this.currentMaze.getStart();
            int[] pos2 = maze.getStart2ndPlayer();
            this.players[0].setX(pos1[0]);
            this.players[0].setY(pos1[1]);
            this.players[1].setX(pos2[0]);
            this.players[1].setY(pos2[1]);

            // Send new maze and player positions to guest
            this.network.envoyer(Request.toString(this.currentMaze));
            this.network.envoyer(Request.toString(this.players[0], 0));
            this.network.envoyer(Request.toString(this.players[1], 1));

            // Notify host UI
            this.notifyAbobserver();
        }
    }

    /**
     * Démarre une partie coopérative avec une taille de labyrinthe par défaut.
     */
    public void startCoop() {
        startCoop(20, 20);
    }

    /**
     * Démarre une partie coopérative en créant le premier labyrinthe.
     * @param width La largeur du labyrinthe.
     * @param height La hauteur du labyrinthe.
     */
    public void startCoop(int width, int height) {
        if (width < 15) width = 15;
        if (height < 15) height = 15;
        CoopMaze maze = (CoopMaze) MazeFactory.createMaze("coop", width, height, Difficulty.Normal, "OmniVue", 0);
        this.setCurrent(maze);
        int[] pos1 = this.currentMaze.getStart();
        int[] pos2 = maze.getStart2ndPlayer();
        Player[] players = this.getPlayers();
        if (pos1 != null) {
            players[0].setX(pos1[0]);
            players[0].setY(pos1[1]);
        }
        if (pos2 != null) {
            players[1].setX(pos2[0]);
            players[1].setY(pos2[1]);
        }
        System.out.println("Mode coopératif démarré :");
    }

}
