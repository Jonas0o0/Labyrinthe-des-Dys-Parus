package fr.univlille.iut.s302.dysparus.network;

import fr.univlille.iut.s302.dysparus.domain.Coop;
import fr.univlille.iut.s302.dysparus.domain.Player;
import fr.univlille.iut.s302.dysparus.utils.Request;

import java.io.*;
import java.net.*;

/**
 * Implémente le côté serveur (hôte) de la communication réseau pour le mode coopératif.
 * Cette classe crée un socket serveur, attend la connexion d'un client (invité),
 * puis gère l'échange de messages pour synchroniser l'état du jeu.
 */
public class Host implements Network {
    private ServerSocket serverSocket;
    private Socket socket;
    private PrintWriter out;
    private BufferedReader in;
    private boolean running = false;
    private Coop coop;

    /**
     * Construit une instance de l'hôte.
     * @param coop la logique du jeu coopératif à synchroniser.
     */
    public Host(Coop coop) {
        this.coop = coop;
    }

    /**
     * Démarre le serveur, attend une connexion et initialise les flux de communication.
     * Lance un thread dédié à l'écoute des messages entrants du client.
     */
    public void start() {
        try {
            this.serverSocket = new ServerSocket(42519); // 4: D 25: Y 19: S
            this.running = true;
            System.out.println("[Serveur] En attente de connexion sur le port 42519...");
            this.socket = this.serverSocket.accept();
            System.out.println("[Serveur] Client connecté : " + socket.getInetAddress());

            this.in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            this.out = new PrintWriter(this.socket.getOutputStream(), true);
            this.coop.startCoop();
            this.envoyer(Request.toString(coop.getCurrentMaze()));
            this.envoyer(Request.toString(coop.getPlayers()[0], 0));
            this.envoyer(Request.toString(coop.getPlayers()[1], 1));

            // Thread d’écoute
            new Thread(() -> {
                try {
                    String msg;
                    while (this.running && (msg = this.in.readLine()) != null) {
                        onMessageRecu(msg);
                    }
                } catch (IOException e) {
                    if (this.running) System.out.println("[Serveur] Erreur de réception : " + e.getMessage());
                }
            }).start();

            this.out.println(Request.toString(true));
        } catch (IOException e) {
            System.out.println("[Serveur] Erreur : " + e.getMessage());
        }
    }

    /**
     * Gère la réception d'un message en provenance du client.
     * Le message est interprété en fonction de son en-tête pour mettre à jour l'état du jeu.
     * @param msg Le message reçu.
     */
    @Override
    public void onMessageRecu(String msg) {
        System.out.println("[Client] Reçu du serveur : " + msg);
        char header = msg.charAt(0);
        if (header== '2'){
            int[] player = Request.toRealPos(msg);
            Player p = this.coop.getPlayer(player[2]);
            p.setX(player[0]);
            p.setY(player[1]);
        }else if (header== '1'){
            this.coop.setCurrent(Request.toRealMaze(msg));
        } else if (header == '0') {
            this.coop.setLoad(Request.toRealBool(msg));
        } else if (header == '4') { // p2_finished
            this.coop.setPlayer2Finished(true);
            if (this.coop.isPlayer1Finished() && this.coop.isPlayer2Finished()) {
                javafx.application.Platform.runLater(() -> {
                this.coop.nextMaze();
                });
            }
        }
        javafx.application.Platform.runLater(() -> {
            this.coop.notifyUI();
        });
    }

    /**
     * Envoie un message au client.
     * @param msg Le message à envoyer.
     */
    @Override
    public void envoyer(String msg) {
        if (this.out != null) this.out.println(msg);
    }

    /**
     * Arrête proprement le serveur et ferme toutes les connexions et flux.
     */
    @Override
    public void stop() {
        try {
            this.running = false;
            if (this.in != null) this.in.close();
            if (this.out != null) this.out.close();
            if (this.socket != null) this.socket.close();
            if (this.serverSocket != null) this.serverSocket.close();
            System.out.println("[Serveur] Arrêté proprement.");
        } catch (IOException e) {
            System.out.println("[Serveur] Erreur lors de l’arrêt : " + e.getMessage());
        }
    }
}
